package com.eipna.centsation.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.eipna.centsation.data.local.TransactionDao;
import com.eipna.centsation.domain.model.Transaction;
import com.eipna.centsation.domain.repository.TransactionRepository;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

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

    @Nullable
    @Override
    public Transaction get(int transactionID) {
        return transactionDao.get(transactionID);
    }
}
