package com.excelcharts.controller;

import com.excelcharts.model.compensation.CompensationAnalytics;
import com.excelcharts.service.CompensationAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CompensationAnalyticsController {
    @Autowired
    private CompensationAnalyticsService compensationAnalyticsService;

    @GetMapping("/")
    public String redirectToAnalytics() {
        return "redirect:/compensation-analytics";
    }

    @GetMapping("/compensation-analytics")
    public String showUploadPage() {
        return "compensation-analytics";
    }

    @PostMapping("/compensation-analytics")
    public String analyzeExcel(@RequestParam("file") MultipartFile file,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            CompensationAnalytics analytics = compensationAnalyticsService.analyze(file);
            model.addAttribute("analytics", analytics);
            return "compensation-analytics";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/compensation-analytics";
        }
    }
}
