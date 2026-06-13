package com.example.data

import kotlinx.coroutines.flow.Flow

class TaxRepository(private val taxDao: TaxDao) {
    val allTaxes: Flow<List<Tax>> = taxDao.getAllTaxes()

    suspend fun getCount(): Int {
        return taxDao.getCount()
    }

    suspend fun insert(tax: Tax) {
        taxDao.insertTax(tax)
    }

    suspend fun update(tax: Tax) {
        taxDao.updateTax(tax)
    }

    suspend fun delete(tax: Tax) {
        taxDao.deleteTax(tax)
    }

    suspend fun getTaxById(id: Long): Tax? {
        return taxDao.getTaxById(id)
    }
}
