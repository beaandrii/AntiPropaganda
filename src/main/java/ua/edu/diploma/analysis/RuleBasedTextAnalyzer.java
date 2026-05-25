package ua.edu.diploma.analysis;

import org.springframework.stereotype.Component;
import ua.edu.diploma.domain.enums.AnalysisSource;
import ua.edu.diploma.domain.enums.RiskLevel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class RuleBasedTextAnalyzer {

    private static final List<PhraseRule> PHRASE_RULES = List.of(
            new PhraseRule("EMOTIONAL_APPEAL", 14, List.of(
                    "ворог", "зрада", "зрадник", "катастроф", "жах", "паніка", "ненавист",
                    "абсолютно", "завжди", "ніколи", "усі знають", "жахлив", "кошмар",
                    "агресор", "геноцид", "винищен", "знищим", "покарання"
            )),
            new PhraseRule("MANIPULATION", 18, List.of(
                    "єдине правильне", "не сумнівай", "не вір офіційн", "приховують правду",
                    "змова", "маніпуля", "пропаганд", "фейк", "обман", "нав'язують",
                    "під контролем", "забороняють говорити", "правда така"
            )),
            new PhraseRule("UNVERIFIED_CLAIM", 16, List.of(
                    "кажуть що", "нібито", "очевидно що", "всі кажуть", "за даними",
                    "експерти стверджують", "джерела повідомляють", "інсайдери",
                    "за інформацією", "неофіційно", "по секрету", "100%", "мільйон"
            )),
            new PhraseRule("DIVISIVE_LANGUAGE", 12, List.of(
                    "наші люди", "чужі сили", "зрадники", "предател", "окупант",
                    "колаборант", "внутрішній ворог", "не такі як ми"
            )),
            new PhraseRule("URGENCY_PRESSURE", 10, List.of(
                    "терміново", "негайно", "зараз же", "останній шанс", "поки не пізно",
                    "часу немає", "дійте швидко"
            ))
    );

    private static final List<PatternRule> PATTERN_RULES = List.of(
            new PatternRule("EXCESSIVE_PUNCTUATION", 8,
                    Pattern.compile("(!{2,}|\\?{2,})")),
            new PatternRule("ALL_CAPS_WORD", 10,
                    Pattern.compile("\\b[А-ЯІЇЄҐA-Z]{4,}\\b")),
            new PatternRule("ANONYMOUS_SOURCE", 12,
                    Pattern.compile("(?i)(анонімн|невідом|не назван|без імен)")),
            new PatternRule("ABSOLUTE_CLAIM", 9,
                    Pattern.compile("(?i)(100\\s*%|усі\\s+без\\s+винятку|кожен\\s+знає)"))
    );

    public AnalysisResult analyze(String text) {
        String normalized = normalize(text);
        List<Map<String, Object>> signals = new ArrayList<>();
        int propagandaWeight = 0;
        int fakeWeight = 0;

        for (PhraseRule rule : PHRASE_RULES) {
            for (String phrase : rule.phrases()) {
                int idx = normalized.indexOf(phrase);
                if (idx >= 0) {
                    signals.add(buildSignal(rule.type(), phrase, extractFragment(text, idx, phrase.length()),
                            rule.weight(), 0.75));
                    propagandaWeight += rule.weight();
                    if ("UNVERIFIED_CLAIM".equals(rule.type()) || "ANONYMOUS_SOURCE".equals(rule.type())) {
                        fakeWeight += rule.weight();
                    }
                    break;
                }
            }
        }

        for (PatternRule rule : PATTERN_RULES) {
            Matcher matcher = rule.pattern().matcher(text);
            if (matcher.find()) {
                String match = matcher.group();
                signals.add(buildSignal(rule.type(), match, match, rule.weight(), 0.65));
                propagandaWeight += rule.weight();
                if ("ANONYMOUS_SOURCE".equals(rule.type()) || "ABSOLUTE_CLAIM".equals(rule.type())) {
                    fakeWeight += rule.weight() + 2;
                }
            }
        }

        if (containsExcessiveCaps(text)) {
            signals.add(buildSignal("EXCESSIVE_CAPS", null, null, 10, 0.6));
            propagandaWeight += 10;
        }

        if (countExclamations(text) >= 3) {
            signals.add(buildSignal("EXCESSIVE_EXCLAMATION", "!!!", null, 8, 0.55));
            propagandaWeight += 8;
        }

        if (!containsSourceHint(normalized)) {
            signals.add(buildSignal("NO_SOURCE", null, null, 8, 0.5));
            fakeWeight += 12;
            propagandaWeight += 4;
        }

        if (text.length() < 80) {
            fakeWeight += 8;
        }

        BigDecimal propagandaScore = toScore(propagandaWeight, 45);
        BigDecimal fakeScore = toScore(fakeWeight, 40);
        RiskLevel riskLevel = toRiskLevel(propagandaScore, fakeScore);
        String explanation = buildExplanation(riskLevel, signals);

        return new AnalysisResult(
                riskLevel,
                propagandaScore,
                fakeScore,
                signals,
                explanation,
                AnalysisSource.RULES
        );
    }

    private static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT)
                .replace('ʼ', '\'')
                .replace('’', '\'');
    }

    private static Map<String, Object> buildSignal(String type, String keyword, String fragment,
                                                     int weight, double confidence) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("type", type);
        map.put("weight", weight);
        map.put("confidence", confidence);
        if (keyword != null) {
            map.put("keyword", keyword);
        }
        if (fragment != null) {
            map.put("fragment", fragment);
        }
        return map;
    }

    private static String extractFragment(String text, int index, int length) {
        int start = Math.max(0, index - 20);
        int end = Math.min(text.length(), index + length + 20);
        String fragment = text.substring(start, end).trim();
        if (start > 0) fragment = "…" + fragment;
        if (end < text.length()) fragment = fragment + "…";
        return fragment;
    }

    private boolean containsExcessiveCaps(String text) {
        long upper = text.chars().filter(Character::isUpperCase).count();
        long letters = text.chars().filter(Character::isLetter).count();
        return letters > 25 && upper > letters * 0.3;
    }

    private int countExclamations(String text) {
        int count = 0;
        for (char c : text.toCharArray()) {
            if (c == '!') count++;
        }
        return count;
    }

    private boolean containsSourceHint(String text) {
        return text.contains("http") || text.contains("www.")
                || text.contains("джерел") || text.contains("посилання")
                || text.contains("звіт") || text.contains("досліджен")
                || text.contains("за даними офіцій") || text.contains("міністерств")
                || text.contains("реuters") || text.contains("bbc")
                || Pattern.compile("«[^»]+»").matcher(text).find();
    }

    private BigDecimal toScore(int weight, int base) {
        return BigDecimal.valueOf(Math.min(100, base + weight)).setScale(2, RoundingMode.HALF_UP);
    }

    private RiskLevel toRiskLevel(BigDecimal propaganda, BigDecimal fake) {
        int max = Math.max(propaganda.intValue(), fake.intValue());
        if (max >= 68) return RiskLevel.HIGH;
        if (max >= 38) return RiskLevel.MEDIUM;
        return RiskLevel.LOW;
    }

    private String buildExplanation(RiskLevel riskLevel, List<Map<String, Object>> signals) {
        if (signals.isEmpty()) {
            return "Явних маніпулятивних маркерів не виявлено. Рекомендуємо перевірити факти у "
                    + "кількох незалежних джерелах та звернути увагу на наявність конкретних посилань.";
        }

        StringBuilder details = new StringBuilder();
        for (Map<String, Object> s : signals) {
            String label = signalLabelUk(String.valueOf(s.get("type")));
            details.append("• ").append(label);
            if (s.get("fragment") != null) {
                details.append(" (фрагмент: «").append(s.get("fragment")).append("»)");
            } else if (s.get("keyword") != null) {
                details.append(" (маркер: «").append(s.get("keyword")).append("»)");
            }
            details.append(". ");
        }

        return switch (riskLevel) {
            case HIGH -> "Високий рівень ризику маніпуляції. " + details
                    + "Рекомендація: не поширювати до перевірки в надійних медіа.";
            case MEDIUM -> "Середній рівень ризику. " + details
                    + "Рекомендація: перевірити джерело, дату та незалежні підтвердження.";
            case LOW -> "Помірні ознаки впливу. " + details
                    + "Рекомендація: уникати емоційних висновків без фактів.";
        };
    }

    static String signalLabelUk(String type) {
        return switch (type) {
            case "EMOTIONAL_APPEAL" -> "Емоційний тиск";
            case "MANIPULATION" -> "Маніпулятивні формулювання";
            case "UNVERIFIED_CLAIM" -> "Неперевірене твердження";
            case "DIVISIVE_LANGUAGE" -> "Поділ на «своїх/чужих»";
            case "URGENCY_PRESSURE" -> "Штучна терміновість";
            case "EXCESSIVE_PUNCTUATION" -> "Надмірна пунктуація";
            case "ALL_CAPS_WORD" -> "Крикливі великі літери";
            case "ANONYMOUS_SOURCE" -> "Анонімне джерело";
            case "ABSOLUTE_CLAIM" -> "Абсолютне узагальнення";
            case "EXCESSIVE_CAPS" -> "Надмірний CAPS LOCK";
            case "EXCESSIVE_EXCLAMATION" -> "Багато знаків оклику";
            case "NO_SOURCE" -> "Відсутність посилання на джерело";
            default -> type;
        };
    }

    private record PhraseRule(String type, int weight, List<String> phrases) {
    }

    private record PatternRule(String type, int weight, Pattern pattern) {
    }
}
