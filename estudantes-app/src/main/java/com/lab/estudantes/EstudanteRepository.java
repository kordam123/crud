package com.lab.estudantes;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Camada de acesso ao banco. Aqui ficam as operações com o EntityManager (JPA).
 * O EntityManager é quem realmente fala com o MySQL.
 */
@ApplicationScoped
public class EstudanteRepository {

    @PersistenceContext // injeta o EntityManager configurado no persistence.xml
    private EntityManager em;

    public List<Estudante> listarTodos() {
        return em.createQuery("SELECT e FROM Estudante e ORDER BY e.id", Estudante.class)
                 .getResultList();
    }

    public Estudante buscarPorId(Long id) {
        return em.find(Estudante.class, id); // retorna null se não existir
    }

    @Transactional
    public Estudante criar(Estudante estudante) {
        estudante.setId(null); // garante INSERT (novo registro)
        em.persist(estudante);
        return estudante;
    }

    @Transactional
    public Estudante atualizar(Long id, Estudante dados) {
        Estudante existente = em.find(Estudante.class, id);
        if (existente == null) {
            return null;
        }
        existente.setNome(dados.getNome());
        existente.setEmail(dados.getEmail());
        existente.setCurso(dados.getCurso());
        existente.setIdade(dados.getIdade());
        return em.merge(existente);
    }

    @Transactional
    public boolean remover(Long id) {
        Estudante existente = em.find(Estudante.class, id);
        if (existente == null) {
            return false;
        }
        em.remove(existente);
        return true;
    }
}