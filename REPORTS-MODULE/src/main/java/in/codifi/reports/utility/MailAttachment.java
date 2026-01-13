package in.codifi.reports.utility;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MailAttachment {
    private byte[] data;
    private String fileName;
    private String fileFormat;
}
