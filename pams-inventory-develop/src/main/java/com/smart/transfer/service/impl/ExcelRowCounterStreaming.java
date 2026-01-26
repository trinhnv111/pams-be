package com.smart.transfer.service.impl;

import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.model.SharedStringsTable;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.Attributes;
import org.xml.sax.ContentHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;
import org.xml.sax.helpers.XMLReaderFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.LongAdder;

public class ExcelRowCounterStreaming {
    public record FileResult(byte[] bytes, long totalRows) {}

    public static FileResult readExcelStreaming(MultipartFile file) throws Exception {
        byte[] bytes = file.getBytes();

        LongAdder totalRows = new LongAdder();

        try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
             OPCPackage pkg = OPCPackage.open(bis)) {

            XSSFReader reader = new XSSFReader(pkg);

            XMLReader parser = fetchSheetParser(); // tạo parser SAX

            // Lấy iterator tất cả sheets
            XSSFReader.SheetIterator sheets = (XSSFReader.SheetIterator) reader.getSheetsData();

            while (sheets.hasNext()) {
                try (InputStream sheetStream = sheets.next()) {
                    InputSource sheetSource = new InputSource(sheetStream);
                    // Gắn handler đếm row cho từng sheet
                    parser.setContentHandler(new RowCountHandler(totalRows));
                    parser.parse(sheetSource);
                }
            }
        }

        return new FileResult(bytes, totalRows.sum());
    }

    private static XMLReader fetchSheetParser() throws SAXException {
        return XMLReaderFactory.createXMLReader();
    }


    private static class RowCountHandler extends DefaultHandler {
        private final LongAdder counter;

        public RowCountHandler(LongAdder counter) {
            this.counter = counter;
        }

        @Override
        public void startElement(String uri, String localName, String name, Attributes attributes)
                throws SAXException {
            if ("row".equals(name)) {
                counter.increment();
            }
        }
    }
}