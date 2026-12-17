package tn.iit.shop.customer.service;

import java.util.List;
import org.springframework.stereotype.Service;
import tn.iit.shop.customer.dto.CustomerDTO;
import tn.iit.shop.customer.exception.*;
import tn.iit.shop.customer.model.Customer;
import tn.iit.shop.customer.repository.CustomerRepository;

@Service
public class CustomerService {
  private final CustomerRepository repository;

  public CustomerService(CustomerRepository repository) {
    this.repository = repository;
  }

  public List<CustomerDTO> findAll() {
    return repository.findAll().stream().map(this::toDTO).toList();
  }

  public CustomerDTO findById(Long id) {
    return toDTO(findEntity(id));
  }

  public CustomerDTO create(CustomerDTO dto) {
    if (repository.existsByEmailIgnoreCase(dto.email().strip()))
      throw new ConflictException("Customer email already exists");
    Customer entity = new Customer();
    copy(dto, entity);
    return toDTO(repository.save(entity));
  }

  public CustomerDTO update(Long id, CustomerDTO dto) {
    Customer entity = findEntity(id);
    if (repository.existsByEmailIgnoreCaseAndIdNot(dto.email().strip(), id))
      throw new ConflictException("Customer email already exists");
    copy(dto, entity);
    return toDTO(repository.save(entity));
  }

  public void delete(Long id) {
    repository.delete(findEntity(id));
  }

  private Customer findEntity(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Customer " + id + " not found"));
  }

  private void copy(CustomerDTO dto, Customer entity) {
    entity.setName(dto.name().strip());
    entity.setEmail(dto.email().strip().toLowerCase(java.util.Locale.ROOT));
  }

  private CustomerDTO toDTO(Customer entity) {
    return new CustomerDTO(entity.getId(), entity.getName(), entity.getEmail());
  }
}
