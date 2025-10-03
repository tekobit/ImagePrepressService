package com.zufarov.ImagePrepressService.io;

import lombok.Getter;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class FileStorageReader implements AutoCloseable {
    //it doubles logic of zipUtils((
    private final ZipFile zipfile;

    @Getter
    private final Path archivePath;

    public FileStorageReader(String zipName, Path targetPath) throws IOException {
        this.archivePath = targetPath.resolve(zipName);
        if (!Files.exists(this.archivePath)) {
            throw new FileNotFoundException("archive not found: " + this.archivePath);
        }
        this.zipfile = new ZipFile(this.archivePath.toFile());
    }

    public InputStream getEntryAsStream(String entryName) throws IOException {
        ZipEntry entry = zipfile.getEntry(entryName);
        if (entry == null) {
            throw new FileNotFoundException(entryName + " not found in archive" + archivePath);
        }
        return zipfile.getInputStream(entry);
    }

    @Override
    public void close() throws IOException {
        if (zipfile != null) {
            zipfile.close();
        }
    }
}
