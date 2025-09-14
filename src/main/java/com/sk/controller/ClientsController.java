package com.sk.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sk.model.Client;
import com.sk.model.ClientDto;
import com.sk.repositories.ClientRepositories;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/clients")
public class ClientsController {

	@Autowired
	private ClientRepositories clientRepos;
	
	@GetMapping({"","/"})
	public String getClients(Model model)
	{
		var clients =clientRepos.findAll(Sort.by(Sort.Direction.DESC,"id"));
		model.addAttribute("clients",clients);
		return "clients/index";
	}
	
	@GetMapping("/create")
	public String createClient(Model model)
	{
		ClientDto clientDto=new ClientDto();
		model.addAttribute("clientDto",clientDto);
		
		return "clients/create";
	}
	
	@PostMapping("/create")
	public String createClient(@Valid @ModelAttribute ClientDto clientDto,BindingResult result)
	{
		if(clientRepos.findByEmail(clientDto.getEmail()) != null )
		{
			result.addError(
					new FieldError("clientDto","email" ,clientDto.getEmail()
							,false, null,null,"Email address is already ")
					);
		}
		
		if(result.hasErrors())
		{
			return "clients/create";
		}
		
		Client client=new Client();
		client.setFirstName(clientDto.getFirstName());
		client.setLastName(clientDto.getLastName());
		client.setEmail(clientDto.getEmail());
		client.setPhone(clientDto.getPhone());
		client.setAddress(clientDto.getAddress());
		client.setStatus(clientDto.getStatus());
		client.setCreatedAt(new Date());
		
		clientRepos.save(client);
		
		
		return "redirect:/clients";
	}
	
	@GetMapping("/edit")
    public String editClient(Model model,@RequestParam int id)	
    {
		Client client=clientRepos.findById(id).orElse(null);
		if(client == null)
		{
			return "redirect:/clients";
		}
		
	ClientDto clientDto =new ClientDto();
	clientDto.setFirstName(client.getFirstName());
	clientDto.setLastName(client.getLastName());
	clientDto.setEmail(client.getEmail());
	clientDto.setPhone(client.getPhone());
	clientDto.setAddress(client.getAddress());
	clientDto.setStatus(client.getStatus());
	
	model.addAttribute("client",client);
	model.addAttribute("clientDto",clientDto);
		
		
		
		return "clients/edit";
    }
	
	@PostMapping("/edit")
	public String EditClient(Model model,@RequestParam int id,
			@Valid @ModelAttribute ClientDto clientDto,
			BindingResult result)
	{
		Client client = clientRepos.findById(id).orElse(null);
		
		if (client == null) {
			
			return "redirect:/clients";
		}
		
		model.addAttribute("client",client);
		
		if (result.hasErrors()) {
			return "clients/edit";
		}
		
		//update client details
		client.setFirstName(clientDto.getFirstName());
		client.setLastName(clientDto.getLastName());
		client.setEmail(clientDto.getEmail());
		client.setPhone(clientDto.getPhone());
		client.setAddress(clientDto.getAddress());
		client.setStatus(clientDto.getStatus());
		
		try {
			// may occur an exception if email is duplicated (email should be unique in db )
			clientRepos.save(client);
		} catch (Exception e) {
			result.addError(
					new FieldError("clientDto","email" ,clientDto.getEmail()
							,false, null,null,"Email address is already ")
					);
			
			return "clients/edit";
		}
		
		return "redirect:/clients";
	}
	
	@GetMapping("/delete")
	public String deleteClient(@RequestParam int id)
	{
		Client client =clientRepos.findById(id).orElse(null);
		
		if (client != null) {
			clientRepos.delete(client);
		}
		
		return "redirect:/clients";
	}
	
	
}
