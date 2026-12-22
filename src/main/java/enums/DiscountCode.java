package enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Defines available discount codes in the online store.
 * Each code contains its string representation and discount percentage.
 */
@Getter
@RequiredArgsConstructor
public enum DiscountCode {
    WELCOME10("welcome10", 10),
    SAVE15("save15", 15),
    SUMMER20("summer20", 20);

    private final String code;
    private final int percentage;
}