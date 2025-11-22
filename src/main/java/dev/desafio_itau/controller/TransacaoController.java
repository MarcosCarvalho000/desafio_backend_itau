package dev.desafio_itau.controller;

import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import dev.desafio_itau.models.Db;
import dev.desafio_itau.models.Estatistica;
import dev.desafio_itau.models.Transacao;

@RestController
public class TransacaoController {

    private Db db;

    public TransacaoController(Db db) {
        this.db = db;

    }

    @PostMapping("/transacao")
    public ResponseEntity<?> novaTransacao(@RequestBody Transacao body) {

        //validar dados
        if (body.getValor() >= 0 && body.getDataHora() != "") {
            //pegar data e hora atual
            OffsetDateTime dataDateTime = OffsetDateTime.now();
            //transformar data e hora do body em OffsetdateTime
            OffsetDateTime bodyDateTime = OffsetDateTime.parse(body.getDataHora());
            
            //comparar data e hora
            if (dataDateTime.compareTo(bodyDateTime) > 0) {

                //adicionar a transacao no banco de dados
                db.add(body);
                return ResponseEntity.status(201).build();
            }
        }
        return ResponseEntity.status(422).build();
    }

    @DeleteMapping("/transacao")
    public void deletartransacoes() {

        db.clean();
    }

    @GetMapping("/estatistica")
    public Estatistica calcularEstatistica() {

        List<Transacao> list = db.transacaosNosUltimos60seg();
        int count = list.size();
        double sum = 0;
        double avg = 0;
        double min = 0;
        double max = 0;

        if (count > 0) {
            Transacao temp;
            for (int i = 0; i<list.size(); i++) {
                for (int j = 0; j<list.size()-1; j++) {
                    if (list.get(j).getValor() > list.get(j+1).getValor()) {

                        temp = list.get(j);
                        list.set(j, list.get(j+1));
                        list.set(j+1, temp);
                    }
                }
                sum += list.get(i).getValor();
            }
            avg = sum/list.size();
            min = list.getFirst().getValor();
            max = list.getLast().getValor();
        }
        return new Estatistica(count,sum,avg,min,max);
    }
}
