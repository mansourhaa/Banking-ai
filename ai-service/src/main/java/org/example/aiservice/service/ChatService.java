package org.example.aiservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.aiservice.dto.ChatRequest;
import org.example.aiservice.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;

    // ═══════════════════════════════════════════════════
    // NORMAL RESPONSE
    // ═══════════════════════════════════════════════════
    public ChatResponse chat(ChatRequest request) {
        try {
            String lang      = detectLanguage(
                    request.getUserMessage(), request.getLangue());
            String qType     = classifyQuestion(
                    request.getUserMessage(), lang);
            String intent    = detectIntent(
                    request.getUserMessage());
            String sentiment = analyzeSentiment(
                    request.getUserMessage());
            String prompt    = buildPrompt(
                    request, lang, qType, intent, sentiment);

            String response  = chatClient.prompt()
                    .user(prompt).call().content();

            response = validateResponse(response, lang);

            boolean    isCredit = detectCredit(
                    request.getUserMessage());
            LoanResult loan     = isCredit
                    ? calculateLoan(request.getUserMessage())
                    : null;

            return ChatResponse.builder()
                    .message(response)
                    .langue(lang)
                    .timestamp(LocalDateTime.now())
                    .isCredit(isCredit)
                    .loanParams(loan)
                    .healthScore(computeHealthScore(request))
                    .questionType(qType)
                    .intent(intent)
                    .sentiment(sentiment)
                    .financialProfile(deriveProfile(request))
                    .build();

        } catch (Exception e) {
            log.error("ChatService error: {}", e.getMessage());
            String lang = request.getLangue() != null
                    ? request.getLangue() : "FR";
            return ChatResponse.builder()
                    .message(fallback(lang))
                    .langue(lang)
                    .timestamp(LocalDateTime.now())
                    .build();
        }
    }

    // ═══════════════════════════════════════════════════
    // STREAMING RESPONSE ← NOUVEAU
    // ═══════════════════════════════════════════════════
    public Flux<String> stream(ChatRequest request) {
        try {
            String lang      = detectLanguage(
                    request.getUserMessage(), request.getLangue());
            String qType     = classifyQuestion(
                    request.getUserMessage(), lang);
            String intent    = detectIntent(
                    request.getUserMessage());
            String sentiment = analyzeSentiment(
                    request.getUserMessage());
            String prompt    = buildPrompt(
                    request, lang, qType, intent, sentiment);

            return chatClient.prompt()
                    .user(prompt)
                    .stream()
                    .content();

        } catch (Exception e) {
            log.error("Stream error: {}", e.getMessage());
            return Flux.just(fallback(
                    request.getLangue() != null
                            ? request.getLangue() : "FR"));
        }
    }

    // ═══════════════════════════════════════════════════
    // 1. LANGUAGE DETECTION
    // ═══════════════════════════════════════════════════
    private String detectLanguage(String msg, String fallback) {
        if (msg == null || msg.isBlank())
            return fallback != null ? fallback : "FR";

        // Arabic unicode detection
        long arabic = msg.chars()
                .filter(c -> c >= 0x0600 && c <= 0x06FF).count();
        if (arabic > 2) return "AR";

        String m = msg.toLowerCase();
        String[] fr = {
                "je","mon","ma","mes","votre","comment","combien",
                "quel","solde","compte","dépense","prêt","carte",
                "bonjour","merci","aide","virement","épargne"
        };
        String[] en = {
                "my","how","what","balance","account","spend",
                "loan","transfer","card","saving","hello",
                "help","money","bank","invest"
        };

        int frScore = 0, enScore = 0;
        for (String w : fr) if (m.contains(w)) frScore++;
        for (String w : en) if (m.contains(w)) enScore++;

        if (frScore == 0 && enScore == 0)
            return fallback != null ? fallback : "FR";
        return frScore >= enScore ? "FR" : "EN";
    }

    // ═══════════════════════════════════════════════════
    // 2. QUESTION CLASSIFICATION
    // ═══════════════════════════════════════════════════
    private String classifyQuestion(String msg, String lang) {
        if (msg == null || msg.isBlank()) return "VAGUE";
        String m = msg.toLowerCase().trim();

        String[] offTopic = {
                "météo","weather","foot","cuisine","recette",
                "politique","médecin","maladie","blague","joke",
                "film","musique","voyage","restaurant","guerre",
                "طقس","كرة","طبخ","سياسة","طبيب","نكتة","سفر"
        };
        for (String w : offTopic)
            if (m.contains(w)) return "OFF_TOPIC";

        String[] vagueExact = {
                "bonjour","salut","hello","hi","aide","help",
                "info","banque","oui","non","ok","merci","thanks",
                "salam","مرحبا","مساعدة","بنك","hey"
        };
        for (String w : vagueExact)
            if (m.equals(w)) return "VAGUE";

        if (m.split("\\s+").length <= 1) return "VAGUE";

        String[] clear = {
                "solde","balance","رصيد","dépense","revenu",
                "virement","spend","income","transfer","carte",
                "card","بطاقة","prêt","loan","crédit","قرض",
                "compte","account","حساب","épargne","saving",
                "dat","invest","combien","mensualité","taux","conseil"
        };
        for (String w : clear)
            if (m.contains(w)) return "CLEAR";

        return m.split("\\s+").length >= 4 ? "CLEAR" : "VAGUE";
    }

    // ═══════════════════════════════════════════════════
    // 3. INTENT DETECTION
    // ═══════════════════════════════════════════════════
    private String detectIntent(String msg) {
        if (msg == null) return "GENERAL";
        String m = msg.toLowerCase();

        if (m.matches(".*(solde|balance|combien.*compte|رصيد).*"))
            return "CHECK_BALANCE";
        if (m.matches(".*(prêt|crédit|emprunt|mensualité|loan|قرض|تمويل).*"))
            return "LOAN_REQUEST";
        if (m.matches(".*(virement|transfert|envoyer|transfer|تحويل).*"))
            return "TRANSFER_INFO";
        if (m.matches(".*(carte|card|بطاقة|gold|platinum|cashback).*"))
            return "CARD_ADVICE";
        if (m.matches(".*(dépense|dépensé|payé|spend|مصاريف|catégorie).*"))
            return "SPENDING_ANALYSIS";
        if (m.matches(".*(épargne|économise|mettre.*côté|saving|ادخار).*"))
            return "SAVINGS_ADVICE";
        if (m.matches(".*(invest|placement|dat|bourse|استثمار|rendement).*"))
            return "INVESTMENT";
        if (m.matches(".*(conseil|recommande|que faire|advice|نصيحة).*"))
            return "FINANCIAL_ADVICE";
        if (m.matches(".*(compte|account|ouvrir|حساب|type.*compte).*"))
            return "ACCOUNT_INFO";

        return "GENERAL";
    }

    // ═══════════════════════════════════════════════════
    // 4. SENTIMENT ANALYSIS
    // ═══════════════════════════════════════════════════
    private String analyzeSentiment(String msg) {
        if (msg == null) return "NEUTRAL";
        String m = msg.toLowerCase();

        String[] urgent = {
                "urgent","immédiat","vite","maintenant",
                "immediately","now","asap","عاجل","الآن"
        };
        String[] negative = {
                "problème","erreur","mauvais","pas content","déçu",
                "frustré","bloqué","impossible","problem","error",
                "bad","not working","مشكلة","خطأ"
        };
        String[] confused = {
                "comprends pas","pas clair","confused",
                "je ne sais pas","لا أفهم","غير واضح"
        };
        String[] positive = {
                "merci","super","excellent","parfait","génial",
                "thanks","great","perfect","شكرا","ممتاز"
        };

        for (String w : urgent)   if (m.contains(w)) return "URGENT";
        for (String w : negative) if (m.contains(w)) return "NEGATIVE";
        for (String w : confused) if (m.contains(w)) return "CONFUSED";
        for (String w : positive) if (m.contains(w)) return "POSITIVE";
        return "NEUTRAL";
    }

    // ═══════════════════════════════════════════════════
    // 5. BUILD PROMPT
    // ═══════════════════════════════════════════════════
    private String buildPrompt(ChatRequest r, String lang,
                               String qType, String intent, String sentiment) {

        String langInstr = switch (lang) {
            case "AR" -> "أجب دائماً بالعربية فقط.";
            case "EN" -> "Always reply in English only.";
            default   -> "Réponds en français uniquement.";
        };
        String clarify = switch (lang) {
            case "AR" -> "سؤالك غير واضح. رصيدك؟ قرض؟ مصاريف؟";
            case "EN" -> "Could you be more specific? (balance, loan, card, expenses?)";
            default   -> "Pouvez-vous préciser ? (solde, prêt, carte, dépenses ?)";
        };
        String offMsg = switch (lang) {
            case "AR" -> "أنا أمير، مساعدك المصرفي. هذا خارج نطاقي. كيف أساعدك ماليًا؟";
            case "EN" -> "I am AMIR, your banking assistant. That's outside my domain. How can I help with your finances?";
            default   -> "Je suis AMIR, assistant bancaire. Hors domaine. Comment vous aider financièrement ?";
        };

        if ("VAGUE".equals(qType))
            return langInstr + "\nRéponds UNIQUEMENT: " + clarify;
        if ("OFF_TOPIC".equals(qType))
            return langInstr + "\nRéponds UNIQUEMENT: " + offMsg;

        // Financial data
        double bal  = safe(r.getTotalBalance());
        double inc  = safe(r.getIncome30d());
        double exp  = safe(r.getExpenses30d());
        double sav  = r.getSavingsRate() != null
                ? r.getSavingsRate().doubleValue() : 0.0;
        int    tr   = r.getTransfersToday() != null
                ? r.getTransfersToday() : 0;
        double net  = inc - exp;
        String top  = r.getTopSpendingCategory() != null
                ? r.getTopSpendingCategory() : "N/A";
        double rat  = inc > 0 ? (exp/inc)*100 : 0;
        int    sc   = computeHealthScore(r);
        String prof = deriveProfile(r);

        // Tone by sentiment
        String tone = switch (sentiment) {
            case "URGENT"   -> "⚡ Client URGENT: 2-3 phrases directes. Va à l'essentiel.";
            case "NEGATIVE" -> "💙 Client frustré: commence par de l'empathie.";
            case "CONFUSED" -> "🤝 Client confus: explique simplement étape par étape.";
            case "POSITIVE" -> "😊 Client satisfait: maintiens l'énergie positive.";
            default         -> "Sois professionnel et chaleureux.";
        };

        // Intent instruction
        String intentInstr = switch (intent) {
            case "CHECK_BALANCE"     -> "Donne UNIQUEMENT le solde exact + 1 conseil lié.";
            case "LOAN_REQUEST"      -> "Calcule la mensualité exacte: montant, taux, durée, mensualité, coût total.";
            case "TRANSFER_INFO"     -> "Explique options et frais (gratuit AI Banking, 1TND national, SWIFT 15TND).";
            case "CARD_ADVICE"       -> "Compare les 3 cartes. Recommande selon le profil financier du client.";
            case "SPENDING_ANALYSIS" -> "Analyse dépenses avec catégorie dominante et ratio revenus/dépenses.";
            case "SAVINGS_ADVICE"    -> "Calcule épargne mensuelle possible + projection 1 an à 2.5%.";
            case "INVESTMENT"        -> "Calcule gains DAT 6m ET 12m avec le vrai solde. Compare.";
            case "FINANCIAL_ADVICE"  -> "3 conseils prioritaires basés sur score " + sc + "/100 et profil " + prof + ".";
            case "ACCOUNT_INFO"      -> "Explique les 3 comptes et recommande selon le profil.";
            default                  -> "Réponds précisément avec les données du client.";
        };

        // Alerts
        StringBuilder alerts = new StringBuilder();
        if (exp > inc && inc > 0)
            alerts.append(String.format(
                    "🚨 Dépenses (%.0f) > Revenus (%.0f TND)\n", exp, inc));
        if (sav < 10 && inc > 0)
            alerts.append(String.format(
                    "⚠️ Épargne faible %.1f%% → compte épargne 2.5%%\n", sav));
        if (bal > 20000)
            alerts.append(String.format(
                    "💡 DAT 12m → +%.0f TND/an disponible\n", bal*0.042));
        if (tr >= 3)
            alerts.append("💳 Virements fréquents → Pack Premium\n");
        if (sc >= 70)
            alerts.append("🌟 Excellente santé financière!\n");
        if (alerts.length() == 0)
            alerts.append("✅ Situation stable\n");

        // History
        String history = "";
        if (r.getHistory() != null && !r.getHistory().isEmpty()) {
            StringBuilder sb = new StringBuilder(
                    "\n=== HISTORIQUE ===\n");
            r.getHistory().stream()
                    .skip(Math.max(0, r.getHistory().size() - 6))
                    .forEach(m -> sb
                            .append(m.getRole().toUpperCase())
                            .append(": ").append(m.getContent())
                            .append("\n"));
            history = sb.toString();
        }

        return String.format("""
            Langue: %s | Intent: %s | Sentiment: %s
            %s

            === AMIR — AI Banking Tunisie ===
            Assistant bancaire IA expert et personnalisé.
            Utilise TOUJOURS les vraies données du client.

            COMPORTEMENT: %s
            INSTRUCTION:  %s

            === DONNÉES CLIENT ===
            Solde:         %.2f TND
            Revenus 30j:   %.2f TND
            Dépenses 30j:  %.2f TND
            Épargne nette: %.2f TND
            Taux épargne:  %.1f%%
            Ratio dep:     %.1f%%
            Top catégorie: %s
            Virements:     %d
            Profil:        %s
            Score santé:   %d/100

            === ALERTES ===
            %s
            === PRODUITS ===
            COMPTES : Courant (gratuit) | Épargne 2.5%%/an → %.0f TND = +%.0f TND/an | Pro
            CARTES  : Classic (gratuit) | Gold 15TND/mois | Platinum 35TND/mois cashback 2%%
            PRÊTS   : Personnel 8%% max 50K | Immo 5.5%% max 500K | Auto 7%% | Étudiant 4%%
            PACKS   : Basic (gratuit) | Silver 9TND | Gold 25TND | Premium 50TND/mois
            DAT     : 6m 3.8%% = +%.0f TND | 12m 4.2%% = +%.0f TND/an
            CONTACT : 71 000 000 | support@aibanking.tn
            %s

            === QUESTION ===
            "%s"

            === RÈGLES ===
            1. Réponds UNIQUEMENT à ce qui est demandé
            2. Minimum 2 chiffres réels du client
            3. Maximum 4-5 phrases
            4. Termine par UNE question de suivi
            5. Jamais "je n'ai pas accès à vos données"
            6. Personnel: "vos %.0f TND" pas "votre solde"
            7. Continue la conversation naturellement
            """,
                lang, intent, sentiment, langInstr,
                tone, intentInstr,
                bal, inc, exp, net, sav, rat,
                top, tr, prof, sc,
                alerts.toString(),
                bal, bal * 0.025,
                bal * 0.019, bal * 0.042,
                history,
                r.getUserMessage(),
                bal
        );
    }

    // ═══════════════════════════════════════════════════
    // CREDIT DETECTION + LOAN CALC
    // ═══════════════════════════════════════════════════
    private boolean detectCredit(String msg) {
        if (msg == null) return false;
        String m = msg.toLowerCase();
        String[] kw = {
                "crédit","credit","prêt","emprunt","mensualité",
                "financement","loan","immobilier","voiture","auto",
                "étudiant","قرض","تمويل","قسط"
        };
        for (String k : kw) if (m.contains(k)) return true;
        return false;
    }

    private LoanResult calculateLoan(String msg) {
        try {
            String m = msg.toLowerCase();
            Pattern ap = Pattern.compile(
                    "(\\d{1,3}(?:[\\s,.]?\\d{3})*)\\s*(?:tnd|dt)?");
            Matcher am = ap.matcher(m);
            double amount = am.find()
                    ? Double.parseDouble(
                    am.group(1).replaceAll("[\\s,.]","")) : 50000;

            Pattern yp = Pattern.compile(
                    "(\\d{1,2})\\s*(?:ans?|années?|year|years|سنة)");
            Matcher ym = yp.matcher(m);
            int years = ym.find()
                    ? Integer.parseInt(ym.group(1)) : 5;

            double rate = m.contains("auto") || m.contains("voiture")
                    ? 7.0 : m.contains("immobilier") || m.contains("maison")
                    ? 5.5 : m.contains("etudiant") || m.contains("étudiant")
                    ? 4.0 : 8.0;

            double mr = rate/100.0/12.0;
            int    n  = years*12;
            double mo = amount*mr/(1-Math.pow(1+mr,-n));
            double to = mo*n;

            return new LoanResult(
                    r2(amount), years, rate,
                    r2(mo), r2(to), r2(to-amount));
        } catch (Exception e) { return null; }
    }

    // ═══════════════════════════════════════════════════
    // HEALTH SCORE + PROFILE
    // ═══════════════════════════════════════════════════
    private int computeHealthScore(ChatRequest r) {
        double bal = safe(r.getTotalBalance());
        double inc = safe(r.getIncome30d());
        double exp = safe(r.getExpenses30d());
        double sav = r.getSavingsRate() != null
                ? r.getSavingsRate().doubleValue() : 0.0;
        int score = 50;
        if      (bal > 20000) score += 20;
        else if (bal > 10000) score += 12;
        else if (bal > 5000)  score += 6;
        else if (bal < 500)   score -= 15;
        if      (sav > 30)    score += 20;
        else if (sav > 20)    score += 12;
        else if (sav > 10)    score += 6;
        else if (sav < 0)     score -= 20;
        if (inc > 0) {
            double rt = exp/inc;
            if      (rt < 0.5) score += 10;
            else if (rt < 0.7) score += 5;
            else if (rt > 1.0) score -= 15;
        }
        return Math.max(0, Math.min(100, score));
    }

    private String deriveProfile(ChatRequest r) {
        double bal = safe(r.getTotalBalance());
        double sav = r.getSavingsRate() != null
                ? r.getSavingsRate().doubleValue() : 0.0;
        double inc = safe(r.getIncome30d());
        double exp = safe(r.getExpenses30d());
        double rat = inc > 0 ? (exp/inc)*100 : 0;
        if (sav > 30 && bal > 15000) return "Wealth Builder 🌟";
        if (sav > 20)                return "Disciplined Saver 💪";
        if (sav > 10)                return "Balanced Manager ⚖️";
        if (rat > 90)                return "High Spender ⚠️";
        if (bal < 1000)              return "Needs Attention 🔴";
        return "Developing Saver 📈";
    }

    // ═══════════════════════════════════════════════════
    // RESPONSE VALIDATION
    // ═══════════════════════════════════════════════════
    private String validateResponse(String res, String lang) {
        if (res == null || res.isBlank()) return fallback(lang);
        if (res.split("\\s+").length < 5) return fallback(lang);
        String[] sentences = res.split("(?<=[.!?])\\s+");
        if (sentences.length > 6) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 5; i++)
                sb.append(sentences[i]).append(" ");
            return sb.toString().trim();
        }
        return res;
    }

    // ═══════════════════════════════════════════════════
    // HELPERS
    // ═══════════════════════════════════════════════════
    private double safe(BigDecimal v) {
        return v != null ? v.doubleValue() : 0.0;
    }
    private double r2(double v) {
        return Math.round(v*100.0)/100.0;
    }
    private String fallback(String lang) {
        return switch (lang != null ? lang : "FR") {
            case "AR" -> "عذراً، خطأ مؤقت. يرجى المحاولة!";
            case "EN" -> "Sorry, temporary error. Try again!";
            default   -> "Désolé, erreur temporaire. Réessayez!";
        };
    }

    public record LoanResult(
            double montant, int dureeAns, double taux,
            double mensualite, double coutTotal, double interets) {}
}