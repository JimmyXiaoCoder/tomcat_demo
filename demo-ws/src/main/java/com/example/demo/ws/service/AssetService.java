package com.example.demo.ws.service;

import java.util.List;
import java.util.stream.Collectors;
import com.example.demo.api.AssetDto;
import com.example.demo.ws.entity.AssetEntity;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.transaction.support.TransactionTemplate;

public class AssetService {

    private SessionFactory sessionFactory;
    private TransactionTemplate transactionTemplate;
    private String assetPrefix = "AST-";

    public void initialize() {
        transactionTemplate.execute(status -> {
            Session session = sessionFactory.getCurrentSession();
            Long count = session.createQuery("select count(a) from AssetEntity a", Long.class).uniqueResult();
            if (count != null && count > 0) {
                return null;
            }
            session.save(new AssetEntity(assetPrefix + "1001", "ACTIVE", "hibernate-h2"));
            session.save(new AssetEntity(assetPrefix + "1002", "INACTIVE", "hibernate-h2"));
            return null;
        });
    }

    public List<AssetDto> listAssets() {
        return transactionTemplate.execute(status -> sessionFactory.getCurrentSession()
                .createQuery("from AssetEntity order by id", AssetEntity.class)
                .getResultList()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList()));
    }

    private AssetDto toDto(AssetEntity entity) {
        return new AssetDto(entity.getId(), entity.getName(), entity.getStatus(), entity.getSource());
    }

    public void setSessionFactory(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void setTransactionTemplate(TransactionTemplate transactionTemplate) {
        this.transactionTemplate = transactionTemplate;
    }

    public void setAssetPrefix(String assetPrefix) {
        this.assetPrefix = assetPrefix;
    }
}
