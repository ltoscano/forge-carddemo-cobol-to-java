package org.carddemo.sharedcore.codec;

/** A field definition: picture, usage, and justification for alphanumeric fields ({@code JUST RIGHT}). */
public record FieldType(Picture picture, Usage usage, boolean justifiedRight) {

    public static FieldType of(String picture, Usage usage) {
        return new FieldType(Picture.parse(picture), usage, false);
    }

    public static FieldType alphanumeric(int length, boolean justifiedRight) {
        return new FieldType(new Picture(true, length, 0, 0, false), Usage.DISPLAY, justifiedRight);
    }

    public FieldType {
        if (picture.alphanumeric() && usage != Usage.DISPLAY) {
            throw new IllegalArgumentException("an alphanumeric field is DISPLAY");
        }
        if (justifiedRight && !picture.alphanumeric()) {
            throw new IllegalArgumentException("JUSTIFIED applies to alphanumeric fields only");
        }
    }

    /** Bytes the field occupies: binary 2, 4 or 8 by digits (1-4, 5-9, 10-18), packed digits/2+1, otherwise one per position. */
    public int byteLength() {
        Picture p = picture;
        return switch (usage) {
            case DISPLAY -> p.length();
            case COMP, COMP_5 -> p.digits() <= 4 ? 2 : p.digits() <= 9 ? 4 : 8;
            case COMP_3 -> p.digits() / 2 + 1;
        };
    }
}
