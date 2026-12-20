
package mapper;

import dto.ComputerDTO;
import dto.ProductDTO;
import dto.SmartphoneDTO;
import model.Computer;
import model.Product;
import model.Smartphone;

public final class ProductMapper {

    private ProductMapper() {}

    public static ProductDTO toProductDTO(Product product) {
        return ProductDTO.builder()
            .id(product.getId())
            .name(product.getName())
            .price(product.getPrice())
            .quantity(product.getQuantity())
            .build();
    }

    public static ComputerDTO toComputerDTO(Computer computer) {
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

    public static SmartphoneDTO toSmartphoneDTO(Smartphone smartphone) {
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
