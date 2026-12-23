package service;

import dto.ComputerDTO;
import dto.ProductDTO;
import dto.SmartphoneDTO;
import exception.InvalidProductException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import repository.inmemory.InMemoryProductRepository;
import service.impl.ProductServiceImpl;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceImplTest {

    private final ProductService service = new ProductServiceImpl(new InMemoryProductRepository());

    @Test
    void createsAndListsElectronics() {
        ProductDTO created = service.createElectronics(
            ProductDTO.builder().name("Speaker").price(BigDecimal.TEN).quantity(0).build());

        assertEquals(created, service.getAllProducts().get(0));
    }

    @ParameterizedTest
    @CsvSource({"'', 10, 1", "Speaker, 0, 1", "Speaker, -1, 1", "Speaker, 10, -1"})
    void rejectsInvalidProduct(String name, BigDecimal price, int quantity) {
        ProductDTO dto = ProductDTO.builder().name(name).price(price).quantity(quantity).build();

        assertThrows(InvalidProductException.class, () -> service.createElectronics(dto));
        assertTrue(service.getAllProducts().isEmpty());
    }

    @Test
    void rejectsComputerWithoutProcessorAndSmartphoneWithoutColor() {
        ComputerDTO computer = ComputerDTO.builder()
            .name("PC").price(BigDecimal.TEN).quantity(1).ram(8).storage(256).build();
        SmartphoneDTO phone = SmartphoneDTO.builder()
            .name("Phone").price(BigDecimal.TEN).quantity(1).batteryCapacity(4000).storage(128).build();

        assertThrows(InvalidProductException.class, () -> service.createComputer(computer));
        assertThrows(InvalidProductException.class, () -> service.createSmartphone(phone));
    }
}
