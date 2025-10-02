package com.zufarov.ImagePrepressService.io;

import com.zufarov.ImagePrepressService.dtos.ProcessingSettingsDto;
import com.zufarov.ImagePrepressService.models.TaskInfo;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static com.zufarov.ImagePrepressService.io.ZipUtils.configureZipOutputStream;

public class ConvertedFileStorageWriter implements AutoCloseable {
    private final ZipOutputStream out;

    public ConvertedFileStorageWriter(String zipName, Path targetPath , TaskInfo taskInfo) throws IOException {
        taskInfo.setArchiveConvertedPath(targetPath.resolve(zipName).toString());


        this.out = configureZipOutputStream(zipName, targetPath);
    }


    public String saveConvertedImage(String fileName, BufferedImage image, ProcessingSettingsDto settings) throws IOException {
        String formatName = settings.getOutputFormat().name().toLowerCase();
        String entryName = fileName.substring(0,fileName.indexOf('.')) + "." + formatName;
        ZipEntry entry = new ZipEntry(entryName);
        out.putNextEntry(entry);

        switch (settings.getOutputFormat()) {
            case JPEG:
                saveJpegWithQuality(image, settings.getJpegQuality(), out);
                break;
            case TIFF:
                saveTiffWithCompression(image, settings.getTiffCompression(), out);
                break;
            default:
                ImageIO.write(image, formatName, out);
                break;
        }
        return entryName;
    }


    private void saveJpegWithQuality(BufferedImage image, float quality, ZipOutputStream zipOut) throws IOException {
        ImageWriter jpegWriter = null;
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(zipOut)) {
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");

            jpegWriter = writers.next();
            jpegWriter.setOutput(ios);

            ImageWriteParam param = jpegWriter.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(quality);

            jpegWriter.write(null, new IIOImage(image, null, null), param);
        } finally {
            if (jpegWriter != null) jpegWriter.dispose();
        }
    }

    private void saveTiffWithCompression(BufferedImage image, ProcessingSettingsDto.TiffCompressionType compressionType, ZipOutputStream zipOut) throws IOException {
        ImageWriter tiffWriter = null;
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(zipOut)) {
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("tiff");

            tiffWriter = writers.next();
            tiffWriter.setOutput(ios);

            ImageWriteParam param = tiffWriter.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionType(compressionType.getCompressionTypeName());
            }

            tiffWriter.write(null, new IIOImage(image, null, null), param);
        } finally {
            if (tiffWriter != null) tiffWriter.dispose();
        }
    }



    @Override
    public void close() throws Exception {
        out.close();
    }

}
