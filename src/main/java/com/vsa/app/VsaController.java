package com.vsa.app;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("shoppingAssistant")
@CrossOrigin(origins = "http://localhost:5173")
public class VsaController {

    @Autowired
    private  VsaService vsaService;




    @PostMapping("/assist")
    public ResponseEntity<?> fetchResponse(@RequestBody ProductRequest productRequest){
        String response = vsaService.generateResponse(productRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


}
