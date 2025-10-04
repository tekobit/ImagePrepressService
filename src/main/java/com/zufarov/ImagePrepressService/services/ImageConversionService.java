package com.zufarov.ImagePrepressService.services;

import com.zufarov.ImagePrepressService.dtos.ProcessingSettingsDto;
import com.zufarov.ImagePrepressService.util.ImageRejectedException;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.color.ColorSpace;
import java.awt.color.ICC_ColorSpace;
import java.awt.color.ICC_Profile;
import java.awt.image.*;
import java.io.IOException;
import java.io.InputStream;

@Service
public class ImageConversionService {
    private static final int A4_SHORT_SIDE_PX = 2480;
    private static final int A4_LONG_SIDE_PX = 3508;

    public BufferedImage processImage(BufferedImage sourceImage, ProcessingSettingsDto settings)
            throws IOException, ImageRejectedException {


        if (sourceImage == null) {
            throw new IOException("Поврежденный файл или не поддерживающийся формат");
        }

        int targetWidth, targetHeight;

        switch (settings.getOrientation()) {
            case PORTRAIT:
                targetWidth = A4_SHORT_SIDE_PX;
                targetHeight = A4_LONG_SIDE_PX;
                break;
            case LANDSCAPE:
                targetWidth = A4_LONG_SIDE_PX;
                targetHeight = A4_SHORT_SIDE_PX;
                break;
            case AUTO:
            default:
                boolean isSourceImageLandscape = sourceImage.getWidth() > sourceImage.getHeight();
                if (isSourceImageLandscape) {
                    targetWidth = A4_LONG_SIDE_PX;
                    targetHeight = A4_SHORT_SIDE_PX;
                } else {
                    targetWidth = A4_SHORT_SIDE_PX;
                    targetHeight = A4_LONG_SIDE_PX;
                }
                break;
        }

        double scale = Math.min((double) targetWidth / sourceImage.getWidth(), (double) targetHeight / sourceImage.getHeight());

        if (scale >= settings.getRejectionThreshold()) {
            String message  = String.format("Низкое разрешение. Требуется увеличение в %.1f раз (порог %.1f)", scale, settings.getRejectionThreshold());
            throw new ImageRejectedException(message);
        }

        int newWidth = (int) Math.round(sourceImage.getWidth() * scale);
        int newHeight = (int) Math.round(sourceImage.getHeight() * scale);

        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, sourceImage.getType() == 0 ? BufferedImage.TYPE_INT_ARGB : sourceImage.getType());
        Graphics2D g2d_resized = resizedImage.createGraphics();
        g2d_resized.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2d_resized.drawImage(sourceImage, 0, 0, newWidth, newHeight, null);
        g2d_resized.dispose();

        BufferedImage canvasRgb = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d_canvas = canvasRgb.createGraphics();

        g2d_canvas.setColor(settings.getPaddingColor());
        g2d_canvas.fillRect(0, 0, targetWidth, targetHeight);

        int x = calculateCoordinate((targetWidth - newWidth), settings.getAlignment(), true);
        int y = calculateCoordinate((targetHeight - newHeight), settings.getAlignment(), false);

        g2d_canvas.drawImage(resizedImage, x, y, null);
        g2d_canvas.dispose();

        return convertToCmyk(canvasRgb, settings.getCmykProfilePath().getProfilePath());
    }


    public BufferedImage convertToRgb(BufferedImage cmykImageFromFile, String profilePath) throws IOException {
        ColorSpace sourceColorSpace = cmykImageFromFile.getColorModel().getColorSpace();

        if (!(sourceColorSpace instanceof ICC_ColorSpace) || sourceColorSpace.getType() != ColorSpace.TYPE_CMYK) {
            ICC_Profile iccProfile = loadIccProfile(profilePath);
            sourceColorSpace = new ICC_ColorSpace(iccProfile);
        }

        BufferedImage rgbImage = new BufferedImage(
                cmykImageFromFile.getWidth(),
                cmykImageFromFile.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );

        ColorSpace sRGB = ColorSpace.getInstance(ColorSpace.CS_sRGB);
        ColorConvertOp rgbConverter = new ColorConvertOp(sourceColorSpace, sRGB, null);

        return rgbConverter.filter(cmykImageFromFile, rgbImage);
    }

    public BufferedImage fixTransparency(BufferedImage image) {
        BufferedImage newImageWithBackground = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        Graphics2D g2d = newImageWithBackground.createGraphics();

        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, newImageWithBackground.getWidth(), newImageWithBackground.getHeight());

        g2d.drawImage(image, 0, 0, null);

        g2d.dispose();

        return newImageWithBackground;
    }

    private BufferedImage convertToCmyk(BufferedImage rgbImage, String profilePath) throws IOException {
        ICC_Profile iccProfile = loadIccProfile(profilePath);
        ColorSpace cmykColorSpace = new ICC_ColorSpace(iccProfile);

        BufferedImage cmykImage = createCmykBufferedImage(rgbImage.getWidth(), rgbImage.getHeight(), cmykColorSpace);

        ColorConvertOp cmykConverter = new ColorConvertOp(
                ColorSpace.getInstance(ColorSpace.CS_sRGB),
                cmykColorSpace,
                null
        );

        return cmykConverter.filter(rgbImage, cmykImage);
    }

    private BufferedImage createCmykBufferedImage(int width, int height, ColorSpace cmykColorSpace) {
        ComponentColorModel ccm = new ComponentColorModel(
                cmykColorSpace, false, false, Transparency.OPAQUE, DataBuffer.TYPE_BYTE);
        WritableRaster raster = ccm.createCompatibleWritableRaster(width, height);
        return new BufferedImage(ccm, raster, ccm.isAlphaPremultiplied(), null);
    }

    private ICC_Profile loadIccProfile(String profilePath) throws IOException {
        try (InputStream profileStream = getClass().getClassLoader().getResourceAsStream(profilePath.replace("src/main/resources/", ""))) {
            if (profileStream == null) {
                throw new IOException("unable to load icc profile " + profilePath);
            }
            return ICC_Profile.getInstance(profileStream);
        }
    }

    private int calculateCoordinate(int space, ProcessingSettingsDto.Alignment alignment, boolean isHorizontal) {
        if (isHorizontal) {
            return switch (alignment) {
                case TOP_LEFT, MIDDLE_LEFT, BOTTOM_LEFT -> 0;
                case TOP_RIGHT, MIDDLE_RIGHT, BOTTOM_RIGHT -> space;
                default -> space / 2;
            };
        } else {
            return switch (alignment) {
                case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> 0;
                case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT -> space;
                default -> space / 2;
            };
        }
    }

}
