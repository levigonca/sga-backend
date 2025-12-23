package com.school.sga.controller;

import com.school.sga.model.Aluno;
import com.school.sga.repository.AlunoRepository;
import com.school.sga.repository.CursoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/alunos")
public class AlunoController {

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @PostMapping
    public ResponseEntity<?> matricular(@RequestBody Aluno aluno) {
        // Valida se o curso existe
        if (aluno.getCurso() != null && aluno.getCurso().getId() != null) {
            if (!cursoRepository.existsById(aluno.getCurso().getId())) {
                 return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Curso não encontrado.");
            }
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("O curso é obrigatório.");
        }

        Aluno novoAluno = alunoRepository.save(aluno);
        return new ResponseEntity<>(novoAluno, HttpStatus.CREATED);
    }

    @GetMapping
    public List<Aluno> listar() {
        return alunoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aluno> buscarPorId(@PathVariable Long id) {
        Optional<Aluno> aluno = alunoRepository.findById(id);
        return aluno.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Aluno> atualizar(@PathVariable Long id, @RequestBody Aluno alunoDetails) {
        return alunoRepository.findById(id)
                .map(aluno -> {
                    aluno.setNome(alunoDetails.getNome());
                    aluno.setMatricula(alunoDetails.getMatricula());
                    aluno.setEmail(alunoDetails.getEmail());
                    // Allow updating course if needed
                    if(alunoDetails.getCurso() != null) {
                        aluno.setCurso(alunoDetails.getCurso());
                    }
                    Aluno atualizado = alunoRepository.save(aluno);
                    return ResponseEntity.ok(atualizado);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarMatricula(@PathVariable Long id) {
        if (!alunoRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        alunoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
