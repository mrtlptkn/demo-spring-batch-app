package com.mrtlptkn.demoapp01.step03;

import org.springframework.batch.item.database.ItemPreparedStatementSetter;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class ProductEntityItemSetter implements ItemPreparedStatementSetter<ProductDto> {


    @Override
    public void setValues(ProductDto item, PreparedStatement ps) throws SQLException {
        ps.setString(1,item.ProductName());
        ps.setBigDecimal(2,item.UnitPrice());
        ps.setInt(3,item.UnitsInStock());
        ps.setDate(4,java.sql.Date.valueOf(LocalDate.now())); // SQL DATE tipine çevirme
    }
}
