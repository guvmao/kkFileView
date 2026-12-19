package cn.keking.service;

import cn.keking.model.FileAttribute;
import cn.keking.model.FileType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileHandlerServiceFileNameParamTests {

    private final FileHandlerService fileHandlerService = new FileHandlerService(null);

    @Test
    void infersFileTypeFromFileNameQueryParamWhenPathHasNoSuffix() {
        String url = "http://oa.jnmdzz.com:8089/seeyon/rest/attachment/file/1983836950946661870"
                + "?token=2f2678f5-9480-4fb1-938b-90a7b2b2ea92&fileName=1983836950946661870.pdf";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.PDF, attribute.getType());
        assertEquals("pdf", attribute.getSuffix());
        assertEquals("1983836950946661870.pdf", attribute.getName());
        assertTrue(attribute.getUrl().contains("fileName=1983836950946661870.pdf"));
    }

    @Test
    void infersFileTypeFromArbitraryQueryParamFileName() {
        String url = "https://files.example/download/1983836950946661870"
                + "?token=abc&name=%E8%B4%A2%E5%8A%A1%E6%8A%A5%E5%91%8A.pdf";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.PDF, attribute.getType());
        assertEquals("pdf", attribute.getSuffix());
        assertEquals("财务报告.pdf", attribute.getName());
    }

    @Test
    void usesLastSuffixedQueryParamInUrlOrder() {
        String url = "https://files.example/download/1983836950946661870?from=a.pdf&to=b.docx";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.OFFICE, attribute.getType());
        assertEquals("docx", attribute.getSuffix());
        assertEquals("b.docx", attribute.getName());
    }

    @Test
    void ignoresQueryParamWithoutSupportedSuffix() {
        String url = "https://files.example/download/1983836950946661870?version=1.0&token=abc";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.OTHER, attribute.getType());
        assertEquals("1983836950946661870", attribute.getSuffix());
    }

    @Test
    void fallsBackToEarlierPathSegmentWithSuffix() {
        String url = "https://files.example/files/report.pdf/download/1983836950946661870";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.PDF, attribute.getType());
        assertEquals("pdf", attribute.getSuffix());
        assertEquals("report.pdf", attribute.getName());
    }

    @Test
    void ignoresQueryParamWithPathCharacters() {
        String url = "https://files.example/download/1983836950946661870?name=/etc/passwd.pdf";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.OTHER, attribute.getType());
    }

    @Test
    void pathSuffixTakesPrecedenceOverQueryParam() {
        String url = "https://files.example/download/report.docx?fileName=report.pdf";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.OFFICE, attribute.getType());
        assertEquals("docx", attribute.getSuffix());
        assertEquals("report.docx", attribute.getName());
    }

    @Test
    void ignoresUnsafeFileNameQueryParam() {
        String url = "https://files.example/download/1983836950946661870?fileName=../../etc/passwd.pdf";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.OTHER, attribute.getType());
        assertEquals("1983836950946661870", attribute.getSuffix());
    }

    @Test
    void decodesFileNameQueryParam() {
        String url = "https://files.example/download/1983836950946661870"
                + "?fileName=%E6%8A%A5%E5%91%8A.pdf";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.PDF, attribute.getType());
        assertEquals("pdf", attribute.getSuffix());
        assertEquals("报告.pdf", attribute.getName());
    }

    @Test
    void noSuffixUrlDoesNotThrowWhenBuildingCacheFileName() {
        String url = "https://files.example.com/hussarApi/attachment/fileDownload"
                + "?fileId=123456789&fullfilename=1.pdf";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.PDF, attribute.getType());
        assertEquals("1.pdf", attribute.getName());
        assertEquals("1.pdf", attribute.getCacheName());
    }

    @Test
    void supportsLowercaseFilenameQueryParam() {
        String url = "https://files.example/download/123?filename=REPORT.DOCX";

        FileAttribute attribute = fileHandlerService.getFileAttribute(url, null);

        assertEquals(FileType.OFFICE, attribute.getType());
        assertEquals("docx", attribute.getSuffix());
        assertEquals("REPORT.DOCX", attribute.getName());
    }
}
