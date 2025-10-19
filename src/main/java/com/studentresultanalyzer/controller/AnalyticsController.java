package com.studentresultanalyzer.controller;

import com.studentresultanalyzer.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    @GetMapping("/overall")
    public ResponseEntity<?> overall() {
        return ResponseEntity.ok(analyticsService.overall());
    }

    @GetMapping("/branch")
    public ResponseEntity<?> branch() {
        return ResponseEntity.ok(analyticsService.byBranch());
    }

    @GetMapping("/top")
    public ResponseEntity<?> top() {
        return ResponseEntity.ok(analyticsService.topByCgpa(5));
    }

    @GetMapping("/trends")
    public ResponseEntity<?> trends() {
        return ResponseEntity.ok(analyticsService.trends());
    }

    @GetMapping("/ranklist")
    public ResponseEntity<?> ranklist(@RequestParam String branch, @RequestParam int semester) {
        return ResponseEntity.ok(analyticsService.ranklist(branch, semester));
    }
}
