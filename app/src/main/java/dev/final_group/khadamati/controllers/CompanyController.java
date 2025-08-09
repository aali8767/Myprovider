package dev.final_group.khadamati.controllers;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;


import dev.final_group.khadamati.Entityes.Company;
import dev.final_group.khadamati.firestore.CompanyRepository;

import java.util.List;

public class CompanyController extends ViewModel {

    private final CompanyRepository repository;

    public CompanyController(CompanyRepository repository) {
        this.repository = repository;
    }

    public void insert(Company item) { repository.insert(item); }
    public void update(Company item) { repository.update(item); }
    public void delete(Company item) { repository.delete(item); }

    public LiveData<Company> getById(String id) { return repository.getById(id); }
    public LiveData<List<Company>> getAll() { return repository.getAll(); }
}
