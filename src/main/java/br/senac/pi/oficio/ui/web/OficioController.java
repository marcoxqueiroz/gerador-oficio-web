package br.senac.pi.oficio.ui.web;

import br.senac.pi.oficio.application.*;
import br.senac.pi.oficio.infra.OficioRepository;
import br.senac.pi.oficio.ui.web.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/oficios")
public class OficioController {

    private final GenerateOficioService generateService;
    private final UpdateOficioService updateService;
    private final DeleteOficioService deleteService;
    private final OficioRepository repo;

    public OficioController(GenerateOficioService generateService,
                            UpdateOficioService updateService,
                            DeleteOficioService deleteService,
                            OficioRepository repo) {
        this.generateService = generateService;
        this.updateService = updateService;
        this.deleteService = deleteService;
        this.repo = repo;
    }

    @PostMapping
    public ResponseEntity<OficioResponse> create(@RequestBody CreateOficioRequest req){
        var created = generateService.generate(req.ano, req.assunto, req.destinatario);
        return ResponseEntity.ok(OficioResponse.from(created));
    }

    @GetMapping
    public List<OficioResponse> list(){
        return repo.findAll().stream().map(OficioResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OficioResponse> get(@PathVariable Long id){
        return repo.findById(id)
                .map(o -> ResponseEntity.ok(OficioResponse.from(o)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<OficioResponse> update(@PathVariable Long id,
                                                 @RequestBody UpdateOficioRequest req){
        var updated = updateService.update(id, req.assunto, req.destinatario);
        return ResponseEntity.ok(OficioResponse.from(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        deleteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
