package service.impl;

import dto.ComputerDTO;
import dto.ProductDTO;
import dto.SmartphoneDTO;
import exception.InvalidProductException;
import exception.ProductAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import mapper.ProductMapper;
import model.Computer;
import model.Electronics;
import model.Product;
import model.Smartphone;
import repository.ProductRepository;
import service.ProductService;
import util.IdGenerator;

import java.util.List;

/**
 * Implements product management operations.
 * Handles retrieving and creating products of different types,
 * validating product data and converting entities into DTOs.
 */
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    /**
     * Retrieves all products stored in the repository.
     *
     * @return list of products represented as DTOs
     */
    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll()
            .stream()
            .map(ProductMapper::toProductDTO)
            .toList();
    }

    /**
     * Creates and saves a new electronics product.
     *
     * @param dto data of the electronics product
     * @return DTO representing the created product
     * @throws InvalidProductException       if the provided product data is invalid
     * @throws ProductAlreadyExistsException if a product with the generated ID
     *                                       already exists
     */
    @Override
    public ProductDTO createElectronics(ProductDTO dto) {
        validateProduct(dto);

        Electronics electronics = new Electronics(
            IdGenerator.nextProductId(),
            dto.getName(),
            dto.getPrice(),
            dto.getQuantity()
        );

        saveProduct(electronics);

        return ProductMapper.toProductDTO(electronics);
    }

    /**
     * Creates and saves a new computer product.
     *
     * @param dto data of the computer, including its technical specifications
     * @return DTO representing the created computer
     * @throws InvalidProductException       if the provided computer data is invalid
     * @throws ProductAlreadyExistsException if a product with the generated ID
     *                                       already exists
     */
    @Override
    public ComputerDTO createComputer(ComputerDTO dto) {
        validateComputer(dto);

        Computer computer = new Computer(
            IdGenerator.nextProductId(),
            dto.getName(),
            dto.getPrice(),
            dto.getQuantity(),
            dto.getProcessor(),
            dto.getRam(),
            dto.getStorage()
        );

        saveProduct(computer);

        return ProductMapper.toComputerDTO(computer);
    }

    /**
     * Creates and saves a new smartphone product.
     *
     * @param dto data of the smartphone, including its technical specifications
     * @return DTO representing the created smartphone
     * @throws InvalidProductException       if the provided smartphone data is invalid
     * @throws ProductAlreadyExistsException if a product with the generated ID
     *                                       already exists
     */
    @Override
    public SmartphoneDTO createSmartphone(SmartphoneDTO dto) {
        validateSmartphone(dto);

        Smartphone smartphone = new Smartphone(
            IdGenerator.nextProductId(),
            dto.getName(),
            dto.getPrice(),
            dto.getQuantity(),
            dto.getColor(),
            dto.getBatteryCapacity(),
            dto.getStorage()
        );

        saveProduct(smartphone);

        return ProductMapper.toSmartphoneDTO(smartphone);
    }

    /**
     * Checks whether a product with the same ID already exists
     * and saves the product in the repository.
     *
     * @param product product to save
     * @throws ProductAlreadyExistsException if a product with the same ID
     *                                       already exists
     */
    private void saveProduct(Product product) {
        if (productRepository.existsById(product.getId())) {
            throw new ProductAlreadyExistsException();
        }

        productRepository.save(product);
    }

    /**
     * Validates the common product data.
     *
     * @param dto product data to validate
     * @throws InvalidProductException if the DTO is null, the name is blank,
     *                                 the price is null or not positive, or the quantity is negative
     */
    private void validateProduct(ProductDTO dto) {
        if (dto == null
            || dto.getName() == null
            || dto.getName().isBlank()
            || dto.getPrice() == null
            || dto.getPrice().signum() <= 0
            || dto.getQuantity() < 0) {
            throw new InvalidProductException();
        }
    }

    /**
     * Validates computer-specific data and common product data.
     *
     * @param dto computer data to validate
     * @throws InvalidProductException if the DTO or any required field
     *                                 is invalid
     */
    private void validateComputer(ComputerDTO dto) {
        if (dto == null
            || dto.getProcessor() == null
            || dto.getProcessor().isBlank()
            || dto.getRam() <= 0
            || dto.getStorage() <= 0) {
            throw new InvalidProductException();
        }

        validateProduct(ProductDTO.builder()
            .name(dto.getName())
            .price(dto.getPrice())
            .quantity(dto.getQuantity())
            .build());
    }

    /**
     * Validates smartphone-specific data and common product data.
     *
     * @param dto smartphone data to validate
     * @throws InvalidProductException if the DTO or any required field
     *                                 is invalid
     */
    private void validateSmartphone(SmartphoneDTO dto) {
        if (dto == null
            || dto.getColor() == null
            || dto.getColor().isBlank()
            || dto.getBatteryCapacity() <= 0
            || dto.getStorage() <= 0) {
            throw new InvalidProductException();
        }

        validateProduct(ProductDTO.builder()
            .name(dto.getName())
            .price(dto.getPrice())
            .quantity(dto.getQuantity())
            .build());
    }
}