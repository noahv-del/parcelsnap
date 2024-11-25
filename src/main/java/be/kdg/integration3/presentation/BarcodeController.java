package be.kdg.integration3.presentation;

import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.repository.BarcodeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
public class BarcodeController {
    private final BarcodeRepository barcodeRepository;

    public BarcodeController(BarcodeRepository barcodeRepository) {
        this.barcodeRepository = barcodeRepository;
    }

    @RequestMapping("/")
    public String getHomeView(){
        return "home";
    }
    @RequestMapping("/data")
    public String getDataView(Model model){
        List<Barcode> barcodes = barcodeRepository.findAll();
        model.addAttribute("barcodes",barcodes);
        return "data";
    }

}
