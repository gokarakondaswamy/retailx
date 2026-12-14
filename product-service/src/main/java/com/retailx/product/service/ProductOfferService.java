package com.retailx.product.service;

import com.retailx.product.constants.ProductConstants;
import com.retailx.product.dto.*;
import com.retailx.product.entity.Product;
import com.retailx.product.entity.ProductOffer;
import com.retailx.product.enums.OfferStatus;
import com.retailx.product.exception.*;
import com.retailx.product.repository.ProductOfferRepository;
import com.retailx.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Service
public class ProductOfferService {


    private final ProductRepository productRepository;

    private  final ProductOfferRepository productOfferRepository;

    public ProductOfferService(ProductRepository productRepository,ProductOfferRepository productOfferRepository){
        this.productRepository=productRepository;
        this.productOfferRepository=productOfferRepository;
    }

    public ProductOffer createOffer(CreateProductOfferRequest request) {
        Product product = productRepository
                .findById(request.getProductId())
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                String.format(
                                        ProductConstants.PRODUCT_NOT_FOUND,
                                        request.getProductId()
                                )
                        )
                );
        if(productOfferRepository.existsByProductIdAndVendorId(request.getProductId(), request.getVendorId())){
            throw new ProductOfferAlreadyExistsException(String.format(ProductConstants.PRODUCT_OFFER_ALREADY_EXISTS,request.getProductId(),request.getVendorId()));
        }
       ProductOffer offer= new ProductOffer();
        offer.setProduct(product);
        offer.setVendorId(request.getVendorId());
        offer.setPrice(request.getPrice());
        offer.setStatus(OfferStatus.ACTIVE);
        return  productOfferRepository.save(offer);
    }

    public List<ProductOffer> findActiveOffersByProductId(Long productId) {

        boolean productExists =productRepository.existsById(productId);

        if(!productExists ){
            throw new ProductNotFoundException(String.format(ProductConstants.PRODUCT_NOT_FOUND,productId));
        }
        return productOfferRepository.findAllByProductIdAndStatus(productId,OfferStatus.ACTIVE);

    }

    public ProductOffer updateProductOfferPrice(Long offerId, UpdateProductOfferPriceRequest productOffer){
        ProductOffer productoffer=productOfferRepository.findById(offerId).orElseThrow(() -> new ProductOfferNotFoundException(String.format(ProductConstants.PRODUCT_OFFER_NOT_FOUND,offerId)));
        productoffer.setPrice(productOffer.getPrice());
        return productOfferRepository.save(productoffer);
    }

    public ProductOffer updateProductOfferStatus(Long offerId, UpdateProductOfferStatus productOffer){
        ProductOffer productoffer=productOfferRepository.findById(offerId).orElseThrow(() -> new ProductOfferNotFoundException(String.format(ProductConstants.PRODUCT_OFFER_NOT_FOUND,offerId)));

            productoffer.setStatus(productOffer.getStatus());

        return productOfferRepository.save(productoffer);
    }

    public BatchProductOfferResponse getBatchProductOffer(BatchProductOfferRequest request){
        Set<Long> uniqueOfferIds = new HashSet<>(request.getOfferIds());
        if(uniqueOfferIds.size() != request.getOfferIds().size()){
            throw  new InvalidBatchOfferRequestException(
                            ProductConstants.DUPLICATE_OFFER_IDS
            );
        }
       List<ProductOffer> offers= productOfferRepository.findAllById(uniqueOfferIds);
       if(offers.size()!=uniqueOfferIds.size()){
          throw  new ProductOfferNotFoundException(
                           ProductConstants.PRODUCT_OFFERS_NOT_FOUND
           );
       }
        boolean hasInactiveOffer = offers.stream() .anyMatch(offer -> offer.getStatus() == OfferStatus.INACTIVE);
       if(hasInactiveOffer){
           throw new InactiveProductOfferException(
                   ProductConstants.INACTIVE_PRODUCT_OFFERS
           );
       }
       List<ProductOfferResponse> productOfferResponse= new ArrayList<>();
       for(ProductOffer offer:offers){
           productOfferResponse.add( toProductOfferResponse(offer));

       }
       BatchProductOfferResponse response = new BatchProductOfferResponse();
        response.setOffers(productOfferResponse);
       return response;
    }
    private ProductOfferResponse toProductOfferResponse(ProductOffer offer) {
        ProductOfferResponse response=new ProductOfferResponse();
        response.setProductId(offer.getProduct().getId());
        response.setProductName(offer.getProduct().getName());
        response.setStatus(offer.getStatus());
        response.setDescription(offer.getProduct().getDescription());
        response.setPrice(offer.getPrice());
        response.setVendorId(offer.getVendorId());
        response.setOfferId(offer.getId());
        return  response;
    }

}
