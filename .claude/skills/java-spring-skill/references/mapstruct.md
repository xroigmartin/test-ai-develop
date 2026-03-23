# MapStruct

MapStruct generates mapping code at compile time — zero reflection, maximum performance.

## Dependency (pom.xml)

```xml
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
    <version>1.5.5.Final</version>
</dependency>
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <annotationProcessorPaths>
            <!-- Lombok MUST be declared before MapStruct -->
            <path>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
            </path>
            <path>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok-mapstruct-binding</artifactId>
                <version>0.2.0</version>
            </path>
            <path>
                <groupId>org.mapstruct</groupId>
                <artifactId>mapstruct-processor</artifactId>
                <version>1.5.5.Final</version>
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
```

---

## Basic Mapper — Entity ↔ DTO

```java
@Mapper(componentModel = "spring")
public interface UserMapper {

    // Entity → Response (field names match — no config needed)
    UserResponse toResponse(User user);

    // Request → Entity (ignore generated fields)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(CreateUserRequest request);

    // List mapping — generated automatically from the single-item method
    List<UserResponse> toResponseList(List<User> users);
}
```

---

## Field Name Differences

```java
@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.name", target = "userName")
    @Mapping(source = "lines", target = "orderLines")
    OrderResponse toResponse(Order order);
}
```

---

## Update Existing Entity (PATCH pattern)

```java
@Mapper(componentModel = "spring")
public interface UserMapper {

    // Updates entity in place — Spring Data dirty checking handles the save
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateUserRequest request, @MappingTarget User user);
}

// Usage in service
@Transactional
public UserResponse update(Long id, UpdateUserRequest request) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id));
    userMapper.updateEntity(request, user); // no save() needed
    return userMapper.toResponse(user);
}
```

---

## Custom Mapping Logic

```java
@Mapper(componentModel = "spring", uses = {AddressMapper.class})
public interface UserMapper {

    @Mapping(target = "fullName", expression = "java(user.getFirstName() + \" \" + user.getLastName())")
    @Mapping(target = "status", qualifiedByName = "mapStatus")
    UserResponse toResponse(User user);

    @Named("mapStatus")
    default String mapStatus(UserStatus status) {
        return status == null ? "UNKNOWN" : status.getDisplayName();
    }
}
```

---

## Injecting Mapper in Service

```java
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;  // injected as Spring bean

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return userRepository.findById(id)
            .map(userMapper::toResponse)
            .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> findAll(Pageable pageable) {
        return userRepository.findAll(pageable)
            .map(userMapper::toResponse);
    }
}
```

---

## PATCH — Ignore Null Fields on Update

When implementing PATCH semantics, null fields in the request should not overwrite existing values:

```java
@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {

    // Only maps non-null fields from request — preserves existing entity values
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void patchEntity(PatchUserRequest request, @MappingTarget User user);
}

// Usage in service
@Transactional
public UserResponse patch(Long id, PatchUserRequest request) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id));
    userMapper.patchEntity(request, user); // only non-null fields are applied
    return userMapper.toResponse(user);
}
```

---

## ❌ Anti-patterns

```java
// ❌ Manual mapping in service — verbose and error-prone at scale
public UserResponse toResponse(User user) {
    return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
}

// ❌ componentModel not set to "spring" — MapStruct won't create a Spring bean
@Mapper  // missing componentModel = "spring" — can't inject with @RequiredArgsConstructor
public interface UserMapper { ... }

// ❌ Lombok processor declared after MapStruct — causes compilation errors
// Always declare Lombok before MapStruct in annotationProcessorPaths

// ❌ Using MapStruct for trivial 1-field records — overkill, use constructor directly
userMapper.toResponse(user); // if UserResponse only has one field, just use: new UserResponse(user.getId())
```
