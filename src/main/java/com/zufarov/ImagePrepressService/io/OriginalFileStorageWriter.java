package com.zufarov.ImagePrepressService.io;

import com.zufarov.ImagePrepressService.models.TaskInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static com.zufarov.ImagePrepressService.io.ZipUtils.configureZipOutputStream;

public class OriginalFileStorageWriter implements AutoCloseable {
    private final ZipOutputStream out;

    public OriginalFileStorageWriter(String zipName, Path targetPath , TaskInfo taskInfo) throws IOException {
        taskInfo.setArchiveOriginalPath(targetPath.resolve(zipName).toString());

        this.out = configureZipOutputStream(zipName, targetPath);
    }

    public List<String> saveOriginalFiles(List<MultipartFile> files) throws IOException {
        List<String> fileNames = new ArrayList<>();
        for (MultipartFile file : files) {
            String entryName = file.getOriginalFilename();

            if (entryName == null || entryName.trim().isEmpty()) {
                throw new IllegalArgumentException("file without name");
            }

            fileNames.add(entryName);

            ZipEntry entry = new ZipEntry(entryName);
            out.putNextEntry(entry);

            file.getInputStream().transferTo(out);

            out.closeEntry();
        }
        out.close();
        return fileNames;
    }

    @Override
    public void close() throws Exception {
        out.close();
    }
}
