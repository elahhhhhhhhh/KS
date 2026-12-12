package ru.university.retail.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ru.university.retail.model.Category;
import ru.university.retail.model.Permission;
import ru.university.retail.model.Product;
import ru.university.retail.model.Role;
import ru.university.retail.model.Sale;
import ru.university.retail.model.SaleItem;
import ru.university.retail.model.Store;
import ru.university.retail.model.Supplier;
import ru.university.retail.model.User;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.PermissionRepository;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.RoleRepository;
import ru.university.retail.repository.SaleRepository;
import ru.university.retail.repository.StoreRepository;
import ru.university.retail.repository.SupplierRepository;
import ru.university.retail.repository.UserRepository;

@Component
@RequiredArgsConstructor
@Profile("!test")
public class DataInitializer implements ApplicationRunner {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PermissionRepository permissionRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        createPermissionsIfNotExists();
        createRolesIfNotExists();
        createUsersIfNotExists();
        createSampleRetailDataIfNotExists();
    }

    public void createUsersIfNotExists() {
        if (!userRepository.findAll().isEmpty())
            return;

        Role roleAdmin = roleRepository.findByTitle("ADMIN").orElseThrow();
        Role roleUser = roleRepository.findByTitle("USER").orElseThrow();
        Role roleManager = roleRepository.findByTitle("MANAGER").orElseThrow();

        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin"))
                .roles(Set.of(roleAdmin))
                .build();
        userRepository.save(admin);

        User user = User.builder()
                .username("user")
                .password(passwordEncoder.encode("user"))
                .roles(Set.of(roleUser))
                .build();
        userRepository.save(user);

        User manager = User.builder()
                .username("manager")
                .password(passwordEncoder.encode("manager"))
                .roles(Set.of(roleManager))
                .build();
        userRepository.save(manager);
    }

    private void createRolesIfNotExists() {
        if (roleRepository.count() == 0) {
            Role userRole = Role.builder().title("USER").build();
            Role moderatorRole = Role.builder().title("MODERATOR").build();
            Role managerRole = Role.builder().title("MANAGER").build();
            Role adminRole = Role.builder().title("ADMIN").build();

            roleRepository.save(userRole);
            roleRepository.save(managerRole);
            roleRepository.save(moderatorRole);
            roleRepository.save(adminRole);

            Permission productRead = permissionRepository.findByPermissionAndOperation("product", "read")
                    .orElseThrow();
            Permission productWrite = permissionRepository.findByPermissionAndOperation("product", "write")
                    .orElseThrow();
            Permission productDelete = permissionRepository.findByPermissionAndOperation("product", "delete")
                    .orElseThrow();

            userRole.setPermissions(new HashSet<>(Set.of(productRead)));
            managerRole.setPermissions(new HashSet<>(Set.of(productRead, productWrite)));
            adminRole.setPermissions(new HashSet<>(Set.of(productRead, productWrite, productDelete)));

            roleRepository.save(userRole);
            roleRepository.save(managerRole);
            roleRepository.save(adminRole);
        }
    }

    private void createPermissionsIfNotExists() {
        if (permissionRepository.count() == 0) {
            permissionRepository.saveAll(List.of(
                    Permission.builder().permission("product").operation("read").build(),
                    Permission.builder().permission("product").operation("write").build(),
                    Permission.builder().permission("product").operation("delete").build()));
        }
    }

    private void createSampleRetailDataIfNotExists() {
        if (saleRepository.count() >= 3) {
            return;
        }

        Category catElectronics = categoryRepository.findByName("Электроника")
                .orElseGet(() -> categoryRepository.save(Category.builder().name("Электроника").build()));
        Category catFurniture = categoryRepository.findByName("Мебель")
                .orElseGet(() -> categoryRepository.save(Category.builder().name("Мебель").build()));
        Category catDishes = categoryRepository.findByName("Посуда")
                .orElseGet(() -> categoryRepository.save(Category.builder().name("Посуда").build()));

        Supplier sup1 = supplierRepository.findByName("ООО Техника")
                .orElseGet(() -> supplierRepository.save(Supplier.builder().name("ООО Техника").contactInfo("tech@mail.ru").build()));
        Supplier sup2 = supplierRepository.findByName("ООО Уют")
                .orElseGet(() -> supplierRepository.save(Supplier.builder().name("ООО Уют").contactInfo("uyut@mail.ru").build()));

        Store store = storeRepository.findAll().stream().findFirst()
                .orElseGet(() -> storeRepository.save(Store.builder().address("ул. Ленина, 10").build()));
        User cashier = userRepository.findByUsername("admin")
                .orElseGet(() -> userRepository.findAll().stream().findFirst().orElseThrow());

        Product laptop = productRepository.save(Product.builder()
                .title("Ноутбук")
                .category(catElectronics)
                .supplier(sup1)
                .price(45000)
                .stockQuantity(12)
                .lastRestockedAt(LocalDate.now())
                .build());

        Product sofa = productRepository.save(Product.builder()
                .title("Диван")
                .category(catFurniture)
                .supplier(sup2)
                .price(15000)
                .stockQuantity(8)
                .lastRestockedAt(LocalDate.now())
                .build());

        Product kettle = productRepository.save(Product.builder()
                .title("Чайник")
                .category(catElectronics)
                .supplier(sup1)
                .price(3000)
                .stockQuantity(15)
                .lastRestockedAt(LocalDate.now())
                .build());

        Product pan = productRepository.save(Product.builder()
                .title("Сковорода")
                .category(catDishes)
                .supplier(sup2)
                .price(2000)
                .stockQuantity(4)
                .lastRestockedAt(LocalDate.now())
                .build());

        Product cup = productRepository.save(Product.builder()
                .title("Кружка")
                .category(catDishes)
                .supplier(sup2)
                .price(500)
                .stockQuantity(25)
                .lastRestockedAt(LocalDate.now())
                .build());

        Sale s1 = Sale.builder().store(store).cashier(cashier).soldAt(LocalDateTime.now().minusDays(2)).build();
        s1.setItems(List.of(
                SaleItem.builder().sale(s1).product(laptop).quantity(2).priceAtSaleTime(laptop.getPrice()).build(),
                SaleItem.builder().sale(s1).product(cup).quantity(2).priceAtSaleTime(cup.getPrice()).build()));

        Sale s2 = Sale.builder().store(store).cashier(cashier).soldAt(LocalDateTime.now().minusDays(1)).build();
        s2.setItems(List.of(
                SaleItem.builder().sale(s2).product(sofa).quantity(1).priceAtSaleTime(sofa.getPrice()).build(),
                SaleItem.builder().sale(s2).product(kettle).quantity(2).priceAtSaleTime(kettle.getPrice()).build()));

        Sale s3 = Sale.builder().store(store).cashier(cashier).soldAt(LocalDateTime.now()).build();
        s3.setItems(List.of(
                SaleItem.builder().sale(s3).product(pan).quantity(2).priceAtSaleTime(pan.getPrice()).build(),
                SaleItem.builder().sale(s3).product(cup).quantity(3).priceAtSaleTime(cup.getPrice()).build()));

        saleRepository.saveAll(List.of(s1, s2, s3));
    }
}
