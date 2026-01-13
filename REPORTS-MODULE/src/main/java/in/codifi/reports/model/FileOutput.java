package in.codifi.reports.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FileOutput {

    private byte[] file;
    private String contentType;
    private String fileName;

    public FileOutput(byte[] file, String contentType, String fileName) {
        this.file = file;
        this.contentType = contentType;
        this.fileName = fileName;
    }

}