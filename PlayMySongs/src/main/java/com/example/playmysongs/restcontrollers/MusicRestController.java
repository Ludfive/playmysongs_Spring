package com.example.playmysongs.restcontrollers;

import com.example.playmysongs.entities.Erro;

import com.example.playmysongs.entities.Music;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("/apis")
public class MusicRestController {
    @Autowired
    private HttpServletRequest request;
    private final String UPLOAD_FOLDER = "src/main/resources/static/uploads/";

    @PostMapping(value = "/add-music")
    public ResponseEntity<Object> addUsuario(@RequestParam("arquivo") MultipartFile file,
                                             @RequestParam("titulo") String titulo,
                                             @RequestParam("artista") String artista,
                                             @RequestParam("estilo") String estilo
    ) {

        try {
            //cria uma pasta na área estática para acomodar os arquivos recebidos, caso não exista
            File uploadFolder = new File(UPLOAD_FOLDER);
            if (!uploadFolder.exists()) uploadFolder.mkdir();
            //criar um nome para o arquivo
            file.transferTo(new File(uploadFolder.getAbsolutePath() + "\\"+titulo+"-"+artista+"-"+estilo+".mp3"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new Erro("Erro ao armazenar o arquivo: " + e.getMessage()));
        }
        return ResponseEntity.ok(new Music(titulo,artista,estilo, file.getName()));
    }

    @GetMapping("find-musics")
    public ResponseEntity<Object> findMusics (){
        File uploadFolder = new File(UPLOAD_FOLDER);
        String[] files = uploadFolder.list();
        List<Music> musicList = new ArrayList<>();
        for (String f : files){
            String titulo = f.substring(0,f.indexOf("-"));
            String artista = f.substring(f.indexOf("-")+1, f.lastIndexOf("-"));
            String estilo = f.substring(f.lastIndexOf("-")+1,f.indexOf("."));

            musicList.add(new Music(titulo,artista,estilo,getHostStatic()+f));
        }

        return ResponseEntity.ok(musicList);
    }

    public String getHostStatic() {
        return "http://"+request.getServerName().toString()+":"+request.getServerPort()+"/uploads/";
    }

}
