package id.co.chubb.findinglocation.service.common;

import id.co.chubb.findinglocation.model.dto.HeaderFindLocationDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class FileReaderService {
    @Value("${app.files.dir}")
    private String filesDir;

    public List<HeaderFindLocationDto> readFile(String fileName) {
        try {
            Reader reader = new FileReader(filesDir + fileName);
            Iterable<CSVRecord> records = CSVFormat.DEFAULT
                    .withHeader(String.valueOf(HeaderFindLocationDto.class))
                    .withFirstRecordAsHeader()
                    .parse(reader);

            List<HeaderFindLocationDto> result = new ArrayList<>();
            for (CSVRecord record : records) {
                HeaderFindLocationDto dto = new HeaderFindLocationDto();
                String nama = record.get("nama");
                String kota = record.get("kota");
                dto.setNama(nama);
                dto.setKota(kota);
                result.add(dto);
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
