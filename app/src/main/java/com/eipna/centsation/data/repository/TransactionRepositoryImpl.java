package com.eipna.centsation.data.repository;

import androidx.annotation.NonNull;

import com.eipna.centsation.data.local.TransactionDao;
import com.eipna.centsation.data.transaction.Transaction;
import com.eipna.centsation.domain.repository.TransactionRepository;

import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class TransactionRepositoryImpl implements TransactionRepository {

    private final TransactionDao transactionDao;

    @Inject
    public TransactionRepositoryImpl(TransactionDao transactionDao) {
        this.transactionDao = transactionDao;
    }

    @NonNull
    @Override
    public List<Transaction> getForSaving(@NonNull String savingID) {
        return transactionDao.getForSaving(savingID);
    }

    @NonNull
    @Override
    public List<Transaction> getAll() {
        return transactionDao.getAll();
    }
}
