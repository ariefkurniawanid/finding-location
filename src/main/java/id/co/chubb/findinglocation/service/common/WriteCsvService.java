package id.co.chubb.findinglocation.service.common;

import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import id.co.chubb.findinglocation.model.response.LocationResponse;
import id.co.chubb.findinglocation.util.MessageUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@Service
public class WriteCsvService {

    public void saveCsvToLocal(String filePath, List<LocationResponse> locationResponseList) {
        try {
            Files.createDirectories(Paths.get(filePath).getParent());

            try (Writer writer = new FileWriter(filePath)) {
                StatefulBeanToCsv<LocationResponse> beanToCsv = new StatefulBeanToCsvBuilder<LocationResponse>(writer)
                        .withApplyQuotesToAll(false)
                        .build();

                beanToCsv.write(locationResponseList);
                MessageUtils.setLogMessage("File CSV berhasil disimpan di: " + filePath, log);
            }
        } catch (Exception e) {
            throw new RuntimeException("Gagal menyimpan file ke direktori: " + e.getMessage());
        }
    }
}
