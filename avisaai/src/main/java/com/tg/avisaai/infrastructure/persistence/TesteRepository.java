package com.tg.avisaai.infrastructure.persistence;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.tg.avisaai.model.Usuario.Teste;

@Repository
public interface TesteRepository extends MongoRepository<Teste, String> {
	
	@Query("{name:'?0'}")
	Teste findItemByName(String name);
	
	
	List<Teste> findAllByCategory(String category);
	
	public long count();
}
