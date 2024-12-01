package be.kdg.integration3.presentation;

import be.kdg.integration3.adapter.EventAdapter;
import be.kdg.integration3.domain.Barcode;
import be.kdg.integration3.processor.DataProcessor;
import be.kdg.integration3.repository.BarcodeRepository;
import be.kdg.integration3.service.ProcessorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
public class BarcodeController {
    private final BarcodeRepository barcodeRepository;
    private final Logger logger = LoggerFactory.getLogger(BarcodeController.class);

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
    @GetMapping("/add")
    public String getAddView() {
        logger.debug("getting add view");
        return "add";
    }
}

