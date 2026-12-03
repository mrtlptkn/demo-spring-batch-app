package com.mrtlptkn.demoapp01.step03;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.database.AbstractPagingItemReader;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.concurrent.CopyOnWriteArrayList;

// Odata desteklen herhangi bir apidin reader yazıyor.

@Component
@StepScope
public class ODataPagedItemReader<T> extends AbstractPagingItemReader<T> {

    private final  String baseUrl;
    private final RestClient restClient;
    private final ParameterizedTypeReference<ODataResponse<T>> responseType; // generic tipi korur; yoksa Jackson elemanları LinkedHashMap yapar
    // Generic ifadeler ile veri okuma işlemi yaparken tip uyumuna dikkat edelim.
    // Not: write akışında cast hatası aldık.


    public ODataPagedItemReader(RestClient restClient, String baseUrl, int pageSize, ParameterizedTypeReference<ODataResponse<T>> responseType){
        this.restClient = restClient;
        this.baseUrl = baseUrl;
        this.responseType = responseType;
        setPageSize(pageSize); // apiden sayfaları çekerken veri bitene kadar bizim belirttiğimiz pageSize değerince sayıları çeker.
    }

    @Override
    protected void doReadPage() { // sayfa bazlı okuma işlemi için kullanılır.
        // okumanın yapıldığı kısım

       if(results == null){
           results = new CopyOnWriteArrayList<>();
       } else
           results.clear(); // okunacak bir şey kalmaması durumu

        int skip = getPage() * getPageSize(); // 1 -> pageSize 20 -> bulunduğumuz sayfaya göre kaç kayıt atlatacağımızı hesaplar.
        int top = getPageSize(); // 20 ise 20 şer kayıt çek her istek de

        ODataResponse<T> response = restClient.get().uri(baseUrl + "?$format=json&$skip={skip}&$top={top}",skip,top).retrieve().body(responseType);

        if(response != null && response.data() != null){
            results.addAll(response.data());
        }

        // results clear edildiğinde ve response veri dönmediği için base class result boş görür ve okumanın bittiğini algılar. artık item write tetiklenmez.

    }
}
