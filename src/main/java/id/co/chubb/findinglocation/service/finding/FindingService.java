package id.co.chubb.findinglocation.service.finding;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import id.co.chubb.findinglocation.model.dto.HeaderFindLocationDto;
import id.co.chubb.findinglocation.model.response.LocationResponse;
import id.co.chubb.findinglocation.service.common.FileReaderService;
import id.co.chubb.findinglocation.service.common.WriteCsvService;
import id.co.chubb.findinglocation.util.MessageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FindingService {

    private final FileReaderService fileReaderService;
    private final WriteCsvService writeCsvService;

    @Value("${app.config.apiToken}")
    private String apiToken;

    @Value("${app.files.dir}")
    private String filesDir;

    public String getLocation(String filename, Boolean useOpenMap) {
        String result;
        try {
            List<HeaderFindLocationDto> headerFindLocationDtos = fileReaderService.readFile(filename);
            if (headerFindLocationDtos.isEmpty()) {
                return null;
            }
            List<LocationResponse> responses = sendRequest(headerFindLocationDtos, useOpenMap);
            if (useOpenMap) {
                writeCsvService.saveCsvToLocal(filesDir + "result_open_map.csv", responses);
            } else {
                writeCsvService.saveCsvToLocal(filesDir + "result_location_iq.csv", responses);
            }
            result = "Success";
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    public List<LocationResponse> sendRequest(List<HeaderFindLocationDto> headerFindLocationDtos, Boolean useOpenMap) {
        List<LocationResponse> locationResponseList = new ArrayList<>();
        try {
            for (HeaderFindLocationDto headerFindLocationDto : headerFindLocationDtos) {
                String spesification = headerFindLocationDto.getNama();
                String city = headerFindLocationDto.getKota();
                if (StringUtils.isNotEmpty(city)) {
                    spesification = spesification + ", " + city;
                }
                String encodedAddress = URLEncoder.encode(spesification, StandardCharsets.UTF_8);
                String url = String.format(
                        "https://us1.locationiq.com/v1/search?key=%s&q=%s&format=json",
                        apiToken, encodedAddress
                );
                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();

                if (useOpenMap) {
                    url = "https://nominatim.openstreetmap.org/search?q=" + encodedAddress + "&format=json&limit=1";
                    request = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .setHeader("User-Agent", "Mozilla/5.0 (JavaApp)")
                            .GET()
                            .build();
                }

                MessageUtils.setLogMessage("Sending GET request to " + url, log);
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    ObjectMapper mapper = new ObjectMapper();
                    JsonNode root = mapper.readTree(response.body());
                    LocationResponse locationResponse = new LocationResponse();
                    if (root.isArray()) {
                        for (JsonNode jsonNode : root) {
                            locationResponse.setName(jsonNode.get("display_name").asText());
                            locationResponse.setLatitude(jsonNode.get("lat").asText());
                            locationResponse.setLongitude(jsonNode.get("lon").asText());
                        }
                    }
                    locationResponseList.add(locationResponse);
                } else {
                    MessageUtils.setErrorLogMessage("Response Not Success with Error Code : " + response.statusCode(), log);
                }
                Thread.sleep(1500);
            }
        } catch (Exception e) {
            MessageUtils.setErrorLogMessage("ERROR LOCATION IQ : " + e.getMessage(), log);
        }
        return locationResponseList;
    }

    //    public List<LocationResponse> getLocationOpenMap(List<HeaderFindLocationDto> headerFindLocationDtos) {
//        try {
//            for (HeaderFindLocationDto headerFindLocationDto : headerFindLocationDtos) {
//                String spesification = headerFindLocationDto.getNama();
//                String city = headerFindLocationDto.getKota();
//                if (StringUtils.isNotEmpty(city)) {
//                    spesification = spesification + ", " + city;
//                }
//                String encodedPlace = URLEncoder.encode(spesification, StandardCharsets.UTF_8.toString());
//
//                // URL Nominatim API (format JSON)
//                String urlString = "https://nominatim.openstreetmap.org/search?q=" + encodedPlace + "&format=json&limit=1";
//
//                URL url = new URL(urlString);
//                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//
//                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (JavaApp)");
//                conn.setRequestMethod("GET");
//
//                if (conn.getResponseCode() != 200) {
//                    throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
//                }
//
//                BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
//
//                String output;
//                StringBuilder response = new StringBuilder();
//                while ((output = br.readLine()) != null) {
//                    response.append(output);
//                }
//                conn.disconnect();
//
//                // Output JSON (Perlu di-parse untuk mengambil lat/lon)
//                System.out.println("Response: " + response.toString());
//            }
//        } catch (Exception e) {
//            MessageUtils.setErrorLogMessage("ERROR OPEN STREET: " + e.getMessage(), log);
//        }
//    }
}
