package com.zufarov.ImagePrepressService.io;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class ZipUtils {
    public static BufferedImage getImageStreamFromZip(Path zipArchivePath, String imageFilename) throws IOException {
        try (ZipFile zipFile = new ZipFile(zipArchivePath.toFile())) {
            ZipEntry entry = zipFile.getEntry(imageFilename);

            try (InputStream inputStream = zipFile.getInputStream(entry)) {

                return ImageIO.read(inputStream);
            }
        }
    }


    public static ZipOutputStream configureZipOutputStream(String zipFileName, Path targetPath) throws IOException {
        Path zipTargetPath = targetPath.resolve(zipFileName);

        FileOutputStream outputStream = new FileOutputStream(zipTargetPath.toFile());
        return new ZipOutputStream(outputStream);
    }
}
