package lk.suxnix.gym.service;

import jakarta.servlet.ServletContext;
import jakarta.ws.rs.WebApplicationException;
import lk.suxnix.gym.util.Env;
import org.apache.commons.io.FilenameUtils;
import org.glassfish.jersey.media.multipart.ContentDisposition;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUploadService {
    private static final String UPLOAD_DIRECTORY_NAME = "/uploads";
    private final ServletContext context;

    public FileUploadService(ServletContext context) {
        this.context = context;
    }

    public FileItem uploadFile(String directoryName, InputStream inputStream, ContentDisposition fileMetaData) {
        String webRelativeDir = UPLOAD_DIRECTORY_NAME + "/" + directoryName;

        Path uploadPath = Paths.get(context.getRealPath(webRelativeDir));
        String extension = FilenameUtils.getExtension(fileMetaData.getFileName());
        String fileName = System.currentTimeMillis() + "." + extension;

        try {
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path targetFile = uploadPath.resolve(fileName);
            Files.copy(inputStream, targetFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);


            String appUrl = Env.get("app.url");
            String contextPath = context.getContextPath();

            String webFilePath = (webRelativeDir + "/" + fileName).replace("\\", "/");

            String url = (contextPath + webFilePath).replaceAll("//+", "/");

            String fullUrl = appUrl.endsWith(contextPath) ? (appUrl + webFilePath) : (appUrl + url);
            fullUrl = fullUrl.replaceAll("(?<!https?:)//+", "/");

            return new FileItem(fileName, fileMetaData.getFileName(), targetFile.toString(), url, fullUrl);

        } catch (IOException e) {
            throw new WebApplicationException("Error while file uploading! Try Again...", e);
        }
    }

    public static class FileItem {
        private final String fileName;
        private final String originalFileName;
        private final String filePath;
        private final String url;
        private final String fullUrl;

        public FileItem(String fileName, String originalFileName, String filePath, String url, String fullUrl) {
            this.fileName = fileName;
            this.originalFileName = originalFileName;
            this.filePath = filePath;
            this.url = url;
            this.fullUrl = fullUrl;
        }

        public String getFileName() { return fileName; }
        public String getOriginalFileName() { return originalFileName; }
        public String getFilePath() { return filePath; }
        public String getUrl() { return url; }
        public String getFullUrl() { return fullUrl; }
    }
}
