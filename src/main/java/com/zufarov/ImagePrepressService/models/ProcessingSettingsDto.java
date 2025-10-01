package com.zufarov.ImagePrepressService.models;

import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Getter
@Setter
public class ProcessingSettingsDto {

    private double rejectionThreshold = 2.0;
    private String paddingColorHex = "#ffffff";
    private Alignment alignment = Alignment.CENTER;

    private OutputFormat outputFormat = OutputFormat.TIFF;
    private float jpegQuality = 0.9f;
    private TiffCompressionType tiffCompression = TiffCompressionType.LZW;


    private PrintProfileType cmykProfilePath = PrintProfileType.COATED_EUROPE;
    private Orientation orientation = Orientation.AUTO;

    public Color getPaddingColor() {
        try {
            return Color.decode(paddingColorHex);
        } catch (NumberFormatException e) {
            return Color.WHITE;
        }
    }

    @Getter
    public enum TiffCompressionType {
        NONE("None"),
        LZW("LZW"),
        ZIP("Deflate"),
        PACKBITS("PackBits");

        private final String compressionTypeName;

        TiffCompressionType(String compressionTypeName) {
            this.compressionTypeName = compressionTypeName;
        }

    }

    public enum Alignment {
        CENTER,
        TOP_LEFT, TOP_CENTER, TOP_RIGHT,
        MIDDLE_LEFT, MIDDLE_RIGHT,
        BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT
    }

    public enum OutputFormat {
        JPEG,
        TIFF
    }

    @Getter
    public enum PrintProfileType {
        COATED_EUROPE("src/main/resources/profiles/PSOcoated_v3.icc"),
        UNCOATED_EUROPE("src/main/resources/profiles/PSOuncoated_v3_FOGRA52.icc"),
        COATED_NORTH_AMERICA("src/main/resources/profiles/GRACoL2013_CRPC6.icc"),
        COATED_JAPAN("src/main/resources/profiles/JapanColor2011Coated.icc");

        private final String profilePath;

        PrintProfileType(String profilePath) {
            this.profilePath = profilePath;
        }

    }

    public enum Orientation {
        AUTO,
        PORTRAIT,
        LANDSCAPE
    }

}
