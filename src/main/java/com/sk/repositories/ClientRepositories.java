package com.sk.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sk.model.Client;
import java.util.List;




public interface ClientRepositories extends JpaRepository<Client,Integer>{

	public Client findByEmail(String email);
}
