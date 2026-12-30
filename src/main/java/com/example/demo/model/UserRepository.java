package com.example.demo.model;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

//DBとのやりとり 自分でSQLを書かなくても、findById()などが使えるようになる
//extends JpaRepository<Member, Long>で findAll()など利用できる
public interface UserRepository extends JpaRepository<User, Long>{
	
	Optional<User> findByLoginId(String loginId);
	
	boolean existsByLoginId(String loginId);
	
	List<User> findByRole(String role);

}
