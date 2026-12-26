package io.destinyos.engines.numerology;

/**
 * The five Pythagorean numbers this engine computes (Master Spec section 16).
 *
 * <p>Maturity, personal year, pinnacles and missing digits appear only in the
 * written reading ({@link NumerologyReadingWriter}).
 */
public enum NumerologyNumberType {
    /** From the birth date alone; no name required. */
    LIFE_PATH,
    /** Sum of every letter in the full name. */
    EXPRESSION,
    /** Sum of the vowels in the full name (Y counts unless another vowel touches it). */
    SOUL_URGE,
    /** Sum of the consonants in the full name (same Y treatment as Soul Urge). */
    PERSONALITY,
    /** The day-of-month component, reduced the same way as Life Path's day component. */
    BIRTHDAY
}
