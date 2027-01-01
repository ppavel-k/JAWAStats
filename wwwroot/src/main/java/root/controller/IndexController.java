package root.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import root.service.ReportService;

import java.time.LocalDate;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class IndexController {

    private final ReportService reportService;

    @GetMapping(value = {"/", ""})
    public String index(Model model) {
        return showYear(LocalDate.now().getYear(), model);
    }

    @GetMapping(value = "year/{year}")
    public String viewYear(@PathVariable Integer year, Model model) {
        if (year == null || year < 1900 || year > 2100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid year: " + year);
        }
        return showYear(year, model);
    }

    @GetMapping(value = {"/index.html", "/index", "/index.htm"})
    public String redirect() {
        return "redirect:/";
    }

    private String showYear(int year, Model model) {
        model.addAttribute("overview", reportService.getOverview(year));
        return "index";
    }
}
