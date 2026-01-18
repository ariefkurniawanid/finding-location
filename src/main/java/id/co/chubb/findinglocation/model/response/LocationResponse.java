package id.co.chubb.findinglocation.model.response;

import com.opencsv.bean.CsvBindByName;
import lombok.Data;

@Data
public class LocationResponse {
    @CsvBindByName(column = "NAMA_TEMPAT")
    private String name;
    @CsvBindByName(column = "LATITUDE")
    private String latitude;
    @CsvBindByName(column = "LONGITUDE")
    private String longitude;
}
