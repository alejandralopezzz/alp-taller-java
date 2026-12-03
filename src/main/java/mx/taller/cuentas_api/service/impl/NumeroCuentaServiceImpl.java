package mx.taller.cuentas_api.service.impl;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import mx.taller.cuentas_api.service.NumeroCuentasService;


@Service 
public class NumeroCuentaServiceImpl implements  NumeroCuentasService{
    private final AtomicLong contador=new AtomicLong(1_000_000_000);

    public String siguiente(){
        return Long.toString(contador.getAndIncrement());
    }

}
