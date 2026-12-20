package service;

import dto.ComputerDTO;
import dto.ProductDTO;
import dto.SmartphoneDTO;

import java.util.List;

public interface ProductService {
    List<ProductDTO> getAllProducts();
    ProductDTO createElectronics(ProductDTO dto);
    ComputerDTO createComputer(ComputerDTO dto);
    SmartphoneDTO createSmartphone(SmartphoneDTO dto);
}