package dev.desafio_itau.models;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Service
public class Db {

    private List<Transacao> database = new ArrayList<>();

    
    public void add(Transacao body) {
        database.add(body);
    }

    public void clean() {
        database.clear();
    }

    public List<Transacao> transacaosNosUltimos60seg() {
        List<Transacao> list = new ArrayList<>();
        //pegar a data e hora atual
        OffsetDateTime dataDateTime = OffsetDateTime.now();

        for (int i = 0; i < database.size(); i++) {
            //transformar string date e hora em OffSetDateTime
            OffsetDateTime date = OffsetDateTime.parse(database.get(i).getDataHora());

            //verificar se a data é a mesma
            if (dataDateTime.getYear() == date.getYear() &&
            dataDateTime.getMonthValue() == date.getMonthValue() &&
            dataDateTime.getDayOfMonth() == date.getDayOfMonth() &&
            dataDateTime.getHour() == date.getHour()) {
                
                //verificar se tem transacoes em 60 seg atras
                if ((dataDateTime.getMinute() * 60 + dataDateTime.getSecond()) - 60 <= date.getMinute() * 60 + date.getSecond()) {
                    //adicionar transacao que foi entre 0 a 60 atras
                    list.add(database.get(i));
                }
            }
            
        }

        return list;
    }
}
