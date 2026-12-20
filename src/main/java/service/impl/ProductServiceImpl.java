package service.impl;

import dto.ComputerDTO;
import dto.ProductDTO;
import dto.SmartphoneDTO;
import exception.InvalidProductException;
import exception.ProductAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import model.Computer;
import model.Electronics;
import model.Product;
import model.Smartphone;
import repository.ProductRepository;
import service.ProductService;
import util.IdGenerator;

import java.util.List;

@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll()
            .stream()
            .map(this::mapToProductDTO)
            .toList();
    }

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

        return mapToProductDTO(electronics);
    }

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

        return mapToComputerDTO(computer);
    }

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

        return mapToSmartphoneDTO(smartphone);
    }

    private void saveProduct(Product product) {
        if (productRepository.existsById(product.getId())) {
            throw new ProductAlreadyExistsException();
        }

        productRepository.save(product);
    }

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

    private ProductDTO mapToProductDTO(Product product) {
        return ProductDTO.builder()
            .id(product.getId())
            .name(product.getName())
            .price(product.getPrice())
            .quantity(product.getQuantity())
            .build();
    }

    private ComputerDTO mapToComputerDTO(Computer computer) {
        return ComputerDTO.builder()
            .id(computer.getId())
            .name(computer.getName())
            .price(computer.getPrice())
            .quantity(computer.getQuantity())
            .processor(computer.getProcessor())
            .ram(computer.getRam())
            .storage(computer.getStorage())
            .build();
    }

    private SmartphoneDTO mapToSmartphoneDTO(Smartphone smartphone) {
        return SmartphoneDTO.builder()
            .id(smartphone.getId())
            .name(smartphone.getName())
            .price(smartphone.getPrice())
            .quantity(smartphone.getQuantity())
            .color(smartphone.getColor())
            .batteryCapacity(smartphone.getBatteryCapacity())
            .storage(smartphone.getStorage())
            .accessories(smartphone.getAccessories())
            .build();
    }
}