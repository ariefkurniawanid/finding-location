package id.co.chubb.findinglocation.controller;

import id.co.chubb.findinglocation.service.common.FileReaderService;
import id.co.chubb.findinglocation.service.finding.FindingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/finding")
@RequiredArgsConstructor
public class FindingController {

    private final FindingService findingService;
    private final FileReaderService fileReaderService;

    @GetMapping("/location")
    public ResponseEntity<?> findingLocation(@RequestParam String filename, @RequestParam(defaultValue = "false") Boolean useOpenMap) {
        String response = findingService.getLocation(filename, useOpenMap);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/getfiles")
    public ResponseEntity<?> findingFiles(@RequestParam(required = false) String filename) {
        fileReaderService.readFile(filename);
        return ResponseEntity.ok().body("Finding Files " + filename);
    }
}
