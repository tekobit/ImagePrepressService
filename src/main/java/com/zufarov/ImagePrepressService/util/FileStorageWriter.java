package com.zufarov.ImagePrepressService.util;

import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class FileStorageWriter implements AutoCloseable {
    private final ZipOutputStream out;

    public FileStorageWriter(Path targetPath) throws IOException {
        FileOutputStream outputStream = new FileOutputStream(targetPath.toFile());
        this.out = new ZipOutputStream(outputStream);
    }

    public void saveImage(String fileName, MultipartFile image, String type) throws IOException {
        ZipEntry e = new ZipEntry(fileName);
        out.putNextEntry(e);
        ImageIO.write(ImageIO.read(image.getInputStream()), type, out);
    }

    @Override
    public void close() throws Exception {
        out.close();
    }
}
