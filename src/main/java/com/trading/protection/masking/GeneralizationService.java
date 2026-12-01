package com.trading.protection.masking;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;

/**
 * 【職責】日期、年齡、地址泛化，降低精確識別風險。
 * <p>【技巧】地址只保留「縣市」；出生日期轉年齡帶（例如 30-39）。
 * <p>【概念】泛化通常不可精確還原；屬去識別化手法之一。
 */
@Service
public class GeneralizationService {

    /**
     * 【職責】地址泛化為縣市（取前兩個行政區片段或前 N 字）。
     */
    public String generalizeAddress(String address) {
        if (address == null || address.isBlank()) {
            return null;
        }
        String trimmed = address.trim();
        // 常見台灣地址：台北市大安區… → 台北市
        int cityIdx = indexOfAny(trimmed, "縣", "市");
        if (cityIdx >= 0) {
            return trimmed.substring(0, cityIdx + 1);
        }
        return trimmed.length() <= 3 ? trimmed : trimmed.substring(0, 3) + "…";
    }

    /**
     * 【職責】出生日期泛化為年齡帶（10 年一檔）。
     */
    public String generalizeAgeBand(LocalDate birthDate, LocalDate asOf) {
        if (birthDate == null) {
            return null;
        }
        int age = Period.between(birthDate, asOf == null ? LocalDate.now() : asOf).getYears();
        if (age < 0) {
            age = 0;
        }
        int lower = (age / 10) * 10;
        int upper = lower + 9;
        return lower + "-" + upper;
    }

    private static int indexOfAny(String text, String... markers) {
        int best = -1;
        for (String m : markers) {
            int i = text.indexOf(m);
            if (i >= 0 && (best < 0 || i < best)) {
                best = i;
            }
        }
        return best;
    }
}
