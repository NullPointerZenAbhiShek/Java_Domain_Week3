package com.weIntern.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.weIntern.entity.Result;
import com.weIntern.repository.ResultRepository;

@Service
public class ResultService {

    @Autowired private ResultRepository repo;

    public void saveResult(Result result) {
        repo.save(result);
    }
}

