package com.eipna.centsation.di;

import com.eipna.centsation.data.repository.SavingRepositoryImpl;
import com.eipna.centsation.data.repository.TransactionRepositoryImpl;
import com.eipna.centsation.domain.repository.SavingRepository;
import com.eipna.centsation.domain.repository.TransactionRepository;

import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class RepositoryModule {

    @Binds
    abstract SavingRepository bindSavingRepository(SavingRepositoryImpl impl);

    @Binds
    abstract TransactionRepository bindTransactionRepository(TransactionRepositoryImpl impl);
}
