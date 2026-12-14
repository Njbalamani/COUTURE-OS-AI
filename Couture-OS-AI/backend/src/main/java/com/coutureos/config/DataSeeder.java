package com.coutureos.config;

import com.coutureos.domain.*;
import com.coutureos.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String DEMO_SLUG = "maison-aurelia";

    private final AppProperties properties;
    private final PasswordEncoder passwordEncoder;
    private final TenantRepository tenantRepository;
    private final UserAccountRepository userRepository;
    private final FashionBrandRepository brandRepository;
    private final DesignerRepository designerRepository;
    private final CollectionRepository collectionRepository;
    private final GarmentRepository garmentRepository;
    private final GarmentComponentRepository componentRepository;
    private final DesignRevisionRepository revisionRepository;
    private final SampleRepository sampleRepository;
    private final SupplierRepository supplierRepository;
    private final FabricRepository fabricRepository;
    private final MaterialBatchRepository batchRepository;
    private final ProductionOrderRepository productionOrderRepository;
    private final ProductionStageRepository stageRepository;
    private final QualityInspectionRepository inspectionRepository;
    private final FashionTrendRepository trendRepository;
    private final InventoryItemRepository inventoryRepository;
    private final SustainabilityRecordRepository sustainabilityRepository;
    private final VirtualShowroomRepository showroomRepository;

    public DataSeeder(AppProperties properties, PasswordEncoder passwordEncoder, TenantRepository tenantRepository,
                      UserAccountRepository userRepository, FashionBrandRepository brandRepository,
                      DesignerRepository designerRepository, CollectionRepository collectionRepository,
                      GarmentRepository garmentRepository, GarmentComponentRepository componentRepository,
                      DesignRevisionRepository revisionRepository, SampleRepository sampleRepository,
                      SupplierRepository supplierRepository, FabricRepository fabricRepository,
                      MaterialBatchRepository batchRepository, ProductionOrderRepository productionOrderRepository,
                      ProductionStageRepository stageRepository, QualityInspectionRepository inspectionRepository,
                      FashionTrendRepository trendRepository, InventoryItemRepository inventoryRepository,
                      SustainabilityRecordRepository sustainabilityRepository, VirtualShowroomRepository showroomRepository) {
        this.properties = properties;
        this.passwordEncoder = passwordEncoder;
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.brandRepository = brandRepository;
        this.designerRepository = designerRepository;
        this.collectionRepository = collectionRepository;
        this.garmentRepository = garmentRepository;
        this.componentRepository = componentRepository;
        this.revisionRepository = revisionRepository;
        this.sampleRepository = sampleRepository;
        this.supplierRepository = supplierRepository;
        this.fabricRepository = fabricRepository;
        this.batchRepository = batchRepository;
        this.productionOrderRepository = productionOrderRepository;
        this.stageRepository = stageRepository;
        this.inspectionRepository = inspectionRepository;
        this.trendRepository = trendRepository;
        this.inventoryRepository = inventoryRepository;
        this.sustainabilityRepository = sustainabilityRepository;
        this.showroomRepository = showroomRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!properties.getSeed().isEnabled() || tenantRepository.findBySlug(DEMO_SLUG).isPresent()) {
            return;
        }
        log.info("Seeding development dataset for tenant {}", DEMO_SLUG);
        Tenant tenant = new Tenant();
        tenant.setName("Maison Aurelia Group");
        tenant.setSlug(DEMO_SLUG);
        tenant.setPlan("ATELIER");
        tenantRepository.save(tenant);
        Long tid = tenant.getId();

        String sharedPassword = passwordEncoder.encode("Couture#2026");
        user(tid, "admin@coutureos.ai", "Aurelia Moreau", UserAccount.Role.BRAND_MANAGER, sharedPassword);
        user(tid, "designer@coutureos.ai", "Kenji Aoyama", UserAccount.Role.DESIGNER, sharedPassword);
        user(tid, "maker@coutureos.ai", "Sofia Lindqvist", UserAccount.Role.MANUFACTURER, sharedPassword);
        user(tid, "sustain@coutureos.ai", "Amara Diallo", UserAccount.Role.SUSTAINABILITY_OFFICER, sharedPassword);
        user(tid, "analyst@coutureos.ai", "Noah Kim", UserAccount.Role.ANALYST, sharedPassword);

        FashionBrand maison = brand(tid, "Maison Aurelia", "Silk, shadow, stillness",
                "A Parisian atelier translating anime cinema light into wearable couture.", 1998);
        FashionBrand kaze = brand(tid, "Atelier Kaze", "Technical poetry",
                "Tokyo-born technicalwear studio exploring modular silhouettes and recycled textiles.", 2016);

        Designer kenji = designer(tid, maison, "Kenji Aoyama", "kenji@maisonaurelia.com",
                "Couture-trained silhouettes with cinematic drape.", "Eveningwear");
        Designer aurelia = designer(tid, maison, "Aurelia Moreau", "aurelia@maisonaurelia.com",
                "Founder. Bias-cut construction and quiet luxury.", "Couture");
        Designer rin = designer(tid, kaze, "Rin Takahashi", "rin@atelierkaze.com",
                "Modular technical garments and recycled fibre research.", "Techwear");

        Collection aurora = collection(tid, maison, "Aurora Silk", "SS", 2026, Collection.LifecycleStatus.RELEASED,
                "A study of dawn light over obsidian water, expressed in silk charmeuse and shadow pleats.",
                "Light remembers what the night forgets",
                "[\"#0B0B0D\",\"#C9A227\",\"#E8E2D4\",\"#7A2E2E\"]");
        Collection nocturne = collection(tid, maison, "Nocturne Tailoring", "FW", 2026, Collection.LifecycleStatus.DEVELOPMENT,
                "Sharp shoulders, softened by liquid wool twill and moonlit linings.",
                "Tailoring for the blue hour",
                "[\"#101418\",\"#3D4A54\",\"#B9A47C\"]");
        Collection kazeTech = collection(tid, kaze, "Kaze Shell Systems", "SS", 2026, Collection.LifecycleStatus.CONCEPT,
                "Modular shells in recycled satin and ripstop for an urban monsoon.",
                "Weather as a second skin",
                "[\"#1A1D1F\",\"#4E6E5D\",\"#D8D2C4\"]");

        Supplier soie = supplier(tid, "Soie de Lyon", "France", "atelier@soiedelyon.fr", "+33 4 78 00 12 12",
                "OEKO-TEX Standard 100; GOTS (silk processing)", 4.8, 82);
        Supplier eco = supplier(tid, "EcoWeave Textiles", "Portugal", "hello@ecoweave.pt", "+351 253 000 111",
                "GRS Recycled; GOTS; Bluesign", 4.6, 91);

        Fabric silk = fabric(tid, soie, "Mulberry Silk Charmeuse", "FAB-SLK-001", "100% Mulberry Silk", 90,
                new BigDecimal("42.50"), "#E8E2D4", 74, "Dry clean only; cool iron on reverse", 8,
                "{\"drape\":\"fluid\",\"sheen\":\"high\",\"opacity\":\"medium\"}");
        Fabric wool = fabric(tid, eco, "Recycled Wool Twill", "FAB-WOL-014", "78% Recycled Wool, 22% Polyamide", 280,
                new BigDecimal("28.90"), "#3D4A54", 88, "Dry clean; steam to refresh", 5,
                "{\"drape\":\"structured\",\"sheen\":\"low\",\"opacity\":\"high\"}");
        Fabric cotton = fabric(tid, eco, "Organic Cotton Poplin", "FAB-COT-022", "100% GOTS Organic Cotton", 120,
                new BigDecimal("14.20"), "#F3EFE6", 93, "Machine wash 30C; line dry", 3,
                "{\"drape\":\"crisp\",\"sheen\":\"matte\",\"opacity\":\"high\"}");
        Fabric satin = fabric(tid, eco, "Seaqual Recycled Satin", "FAB-SAT-009", "62% Recycled Polyester, 38% Seaqual Marine Fibre", 160,
                new BigDecimal("19.75"), "#1A1D1F", 86, "Machine wash cold; gentle cycle", 12,
                "{\"drape\":\"fluid\",\"sheen\":\"high\",\"opacity\":\"high\"}");

        batch(tid, silk, "SLK-2601", new BigDecimal("320.00"), "Italy", "TRACE-SLK-2601A", MaterialBatch.Status.RELEASED);
        batch(tid, wool, "WOL-2602", new BigDecimal("540.00"), "Portugal", "TRACE-WOL-2602B", MaterialBatch.Status.RELEASED);
        batch(tid, cotton, "COT-2603", new BigDecimal("760.00"), "Turkey", "TRACE-COT-2603C", MaterialBatch.Status.IN_TESTING);
        batch(tid, satin, "SAT-2604", new BigDecimal("410.00"), "Spain", "TRACE-SAT-2604D", MaterialBatch.Status.RECEIVED);

        Garment gown = garment(tid, aurora, kenji, "Aurora Gown", "AUR-GWN-001", "Eveningwear", "Column",
                "Bias-cut charmeuse column with a hand-finished dawn pleat at the shoulder.",
                Garment.Status.APPROVED, false, "Champagne Dawn",
                "[\"#E8E2D4\",\"#C9A227\"]", new BigDecimal("1850.00"));
        Garment lumiere = garment(tid, aurora, kenji, "Lumiere Bias Dress", "AUR-DRS-002", "Eveningwear", "Bias",
                "Slip dress in liquid satin with an asymmetric moonlit seam.",
                Garment.Status.IN_PRODUCTION, false, "Obsidian",
                "[\"#0B0B0D\",\"#7A2E2E\"]", new BigDecimal("1240.00"));
        Garment blazer = garment(tid, nocturne, aurelia, "Nocturne Blazer", "NOC-BLZ-001", "Tailoring", "Sharp Shoulder",
                "Sculpted wool twill blazer with satin lapel facing.",
                Garment.Status.SAMPLE, false, "Blue Hour",
                "[\"#101418\",\"#B9A47C\"]", new BigDecimal("1680.00"));
        Garment cargo = garment(tid, kazeTech, rin, "Kaze Cargo Shell", "KZE-SHL-001", "Outerwear", "Utility Shell",
                "Modular cargo shell with detachable storm yoke, cut from recycled satin.",
                Garment.Status.AI_CONCEPT, true, "Monsoon",
                "[\"#1A1D1F\",\"#4E6E5D\"]", new BigDecimal("520.00"));
        garment(tid, aurora, kenji, "Silk Column Concept", "AUR-CPT-003", "Eveningwear", "Column",
                "AI concept exploring molten gold pleating and a trailing hem.",
                Garment.Status.AI_CONCEPT, true, "Molten Gold", "[\"#C9A227\",\"#0B0B0D\"]", null);
        garment(tid, nocturne, aurelia, "Atelier Cape", "NOC-CPE-002", "Outerwear", "Cape",
                "Draft cape in double-faced wool with an internal harness.",
                Garment.Status.DRAFT, false, "Slate", "[\"#3D4A54\"]", new BigDecimal("2100.00"));

        component(tid, gown, "Bodice", "PANEL", silk, 2, "Bias-cut front and back bodice panels");
        component(tid, gown, "Skirt", "PANEL", silk, 3, "Full-length charmeuse skirt panels");
        component(tid, gown, "Lining", "LINING", silk, 1, "Silk habotai lining");
        component(tid, lumiere, "Bias Shell", "PANEL", satin, 2, "Single bias shell");
        revision(tid, gown, 1, "Initial tech pack", "{\"fit\":\"column\",\"length\":\"floor\"}", false);
        revision(tid, gown, 2, "Adjusted shoulder pleat depth", "{\"pleatDepthMm\":18}", false);
        revision(tid, cargo, 1, "AI concept generated", "{\"model\":\"style-conceptor-v1\"}", true);

        sample(tid, aurora, gown, "SMP-AUR-001", Sample.Status.APPROVED, LocalDate.now().minusDays(30), "Final runway sample approved.");
        sample(tid, aurora, lumiere, "SMP-AUR-002", Sample.Status.RECEIVED, LocalDate.now().plusDays(7), "Awaiting fit review.");
        sample(tid, nocturne, blazer, "SMP-NOC-001", Sample.Status.IN_PRODUCTION, LocalDate.now().plusDays(14), "Shoulder balance under review.");

        ProductionOrder completed = order(tid, gown, "PO-2026-001", 40, ProductionOrder.Status.COMPLETED, "Line A", new BigDecimal("218.00"), "Atelier Lyon");
        ProductionStage cutting = stage(tid, completed, "CUTTING", 1, ProductionStage.Status.COMPLETE, new BigDecimal("6"));
        stage(tid, completed, "STITCHING", 2, ProductionStage.Status.COMPLETE, new BigDecimal("16"));
        stage(tid, completed, "FINISHING", 3, ProductionStage.Status.COMPLETE, new BigDecimal("5"));
        ProductionStage qc = stage(tid, completed, "QUALITY_CONTROL", 4, ProductionStage.Status.COMPLETE, new BigDecimal("3"));
        inspection(tid, completed, cutting, "CUT_VERIFICATION", QualityInspection.Result.PASS, 0, "Sofia Lindqvist", "Grain line within tolerance.");
        inspection(tid, completed, qc, "FINAL_QC", QualityInspection.Result.PASS, 0, "Sofia Lindqvist", "All 40 units passed final inspection.");

        ProductionOrder active = order(tid, gown, "PO-2026-002", 25, ProductionOrder.Status.IN_PROGRESS, "Line B", new BigDecimal("221.50"), "Atelier Lyon");
        stage(tid, active, "CUTTING", 1, ProductionStage.Status.COMPLETE, new BigDecimal("6"));
        stage(tid, active, "STITCHING", 2, ProductionStage.Status.IN_PROGRESS, new BigDecimal("16"));
        stage(tid, active, "FINISHING", 3, ProductionStage.Status.PENDING, new BigDecimal("5"));
        stage(tid, active, "QUALITY_CONTROL", 4, ProductionStage.Status.PENDING, new BigDecimal("3"));

        ProductionOrder hold = order(tid, lumiere, "PO-2026-003", 30, ProductionOrder.Status.QUALITY_HOLD, "Line A", new BigDecimal("164.00"), "Atelier Porto");
        ProductionStage holdCut = stage(tid, hold, "CUTTING", 1, ProductionStage.Status.COMPLETE, new BigDecimal("5"));
        stage(tid, hold, "STITCHING", 2, ProductionStage.Status.BLOCKED, new BigDecimal("14"));
        stage(tid, hold, "FINISHING", 3, ProductionStage.Status.PENDING, new BigDecimal("4"));
        ProductionStage holdQc = stage(tid, hold, "QUALITY_CONTROL", 4, ProductionStage.Status.PENDING, new BigDecimal("3"));
        inspection(tid, hold, holdCut, "CUT_VERIFICATION", QualityInspection.Result.FAIL, 3, "Sofia Lindqvist",
                "Three panels cut off-grain; order paused pending re-cut.");

        trend(tid, "SS26", "Color", "Molten Gold", FashionTrend.Direction.RISING, 0.86, "Runway synthesis + retail sell-through",
                "Warm metallic golds are accelerating across eveningwear and accessories.", "#C9A227,#E8D9A0", LocalDate.now().minusDays(4));
        trend(tid, "SS26", "Silhouette", "Soft Column", FashionTrend.Direction.RISING, 0.78, "Runway synthesis",
                "Floor-length softened columns replace exaggerated volume in eveningwear.", null, LocalDate.now().minusDays(7));
        trend(tid, "FW26", "Material", "Recycled Wool Twill", FashionTrend.Direction.RISING, 0.82, "Supplier signals",
                "Recycled wool twill demand is up across tailoring; capacity tightens in Q3.", "#3D4A54", LocalDate.now().minusDays(2));
        trend(tid, "FW26", "Color", "Blue Hour", FashionTrend.Direction.STABLE, 0.64, "Editorial analysis",
                "Deep slate blues hold steady for tailoring and outerwear.", "#101418,#3D4A54", LocalDate.now().minusDays(9));
        trend(tid, "SS26", "Texture", "Liquid Satin", FashionTrend.Direction.RISING, 0.74, "Retail search trends",
                "High-sheen satin continues to trend in occasionwear.", "#1A1D1F", LocalDate.now().minusDays(6));
        trend(tid, "SS26", "Detail", "Detachable Utility", FashionTrend.Direction.DECLINING, 0.58, "Retail search trends",
                "Detachable utility detailing is softening after two strong seasons.", null, LocalDate.now().minusDays(12));

        inventory(tid, InventoryItem.Kind.FABRIC, silk, null, "Lyon Warehouse / A2", new BigDecimal("260.00"), "m", new BigDecimal("100.00"));
        inventory(tid, InventoryItem.Kind.FABRIC, wool, null, "Porto Warehouse / B1", new BigDecimal("410.00"), "m", new BigDecimal("150.00"));
        inventory(tid, InventoryItem.Kind.FABRIC, satin, null, "Lyon Warehouse / A4", new BigDecimal("85.00"), "m", new BigDecimal("120.00"));
        inventory(tid, InventoryItem.Kind.GARMENT, null, gown, "Paris Studio / Rail 1", new BigDecimal("12.00"), "units", new BigDecimal("5.00"));

        sustainability(tid, gown, SustainabilityRecord.RecordType.REPAIR, new BigDecimal("0.40"), new BigDecimal("1.20"),
                SustainabilityRecord.Status.VERIFIED, "Atelier repair of shoulder pleat.", "Aurelia Atelier Paris");
        sustainability(tid, lumiere, SustainabilityRecord.RecordType.RECYCLE, new BigDecimal("2.10"), new BigDecimal("5.40"),
                SustainabilityRecord.Status.VERIFIED, "Satin offcuts recycled through EcoWeave.", "EcoWeave Textiles");
        sustainability(tid, gown, SustainabilityRecord.RecordType.REUSE, new BigDecimal("1.60"), new BigDecimal("3.10"),
                SustainabilityRecord.Status.LOGGED, "Archive gown re-entered rental program.", "Aurelia Archive");
        sustainability(tid, null, SustainabilityRecord.RecordType.MATERIAL_RECOVERY, new BigDecimal("3.20"), new BigDecimal("7.80"),
                SustainabilityRecord.Status.LOGGED, "Fibre recovery from cutting waste.", "EcoWeave Textiles");
        sustainability(tid, null, SustainabilityRecord.RecordType.DISPOSAL, new BigDecimal("0.50"), BigDecimal.ZERO,
                SustainabilityRecord.Status.CLOSED, "Non-recoverable blended trim disposed.", "Local compliance partner");

        VirtualShowroom showroom = new VirtualShowroom();
        showroom.setTenantId(tid);
        showroom.setCollection(aurora);
        showroom.setName("Aurora Runway");
        showroom.setSlug("aurora-runway");
        showroom.setDescription("A cinematic runway through dawn light and obsidian water. Anime-inspired lighting, couture restraint.");
        showroom.setThemeJson("{\"palette\":[\"#0B0B0D\",\"#C9A227\",\"#E8E2D4\"],\"lighting\":\"anime-noir\",\"runway\":\"obsidian\",\"accent\":\"#7A2E2E\"}");
        showroom.setPublished(true);
        showroomRepository.save(showroom);

        log.info("Seed complete: tenant={} users=5 garments=6 productionOrders=3", tenant.getSlug());
    }

    private void user(Long tid, String email, String name, UserAccount.Role role, String hash) {
        UserAccount user = new UserAccount();
        user.setTenantId(tid);
        user.setEmail(email);
        user.setFullName(name);
        user.setRole(role);
        user.setPasswordHash(hash);
        userRepository.save(user);
    }

    private FashionBrand brand(Long tid, String name, String tagline, String story, int founded) {
        FashionBrand brand = new FashionBrand();
        brand.setTenantId(tid);
        brand.setName(name);
        brand.setTagline(tagline);
        brand.setStory(story);
        brand.setFoundedYear(founded);
        return brandRepository.save(brand);
    }

    private Designer designer(Long tid, FashionBrand brand, String name, String email, String bio, String specialty) {
        Designer designer = new Designer();
        designer.setTenantId(tid);
        designer.setBrand(brand);
        designer.setFullName(name);
        designer.setEmail(email);
        designer.setBio(bio);
        designer.setSpecialty(specialty);
        return designerRepository.save(designer);
    }

    private Collection collection(Long tid, FashionBrand brand, String name, String season, int year,
                                  Collection.LifecycleStatus status, String description, String tagline, String palette) {
        Collection collection = new Collection();
        collection.setTenantId(tid);
        collection.setBrand(brand);
        collection.setName(name);
        collection.setSeason(season);
        collection.setYear(year);
        collection.setLifecycleStatus(status);
        collection.setDescription(description);
        collection.setHeroTagline(tagline);
        collection.setPaletteJson(palette);
        return collectionRepository.save(collection);
    }

    private Supplier supplier(Long tid, String name, String country, String email, String phone,
                              String certifications, double rating, int sustainability) {
        Supplier supplier = new Supplier();
        supplier.setTenantId(tid);
        supplier.setName(name);
        supplier.setCountry(country);
        supplier.setContactEmail(email);
        supplier.setPhone(phone);
        supplier.setCertifications(certifications);
        supplier.setRating(rating);
        supplier.setSustainabilityScore(sustainability);
        return supplierRepository.save(supplier);
    }

    private Fabric fabric(Long tid, Supplier supplier, String name, String sku, String composition, int gsm,
                          BigDecimal price, String color, int sustainability, String care, int stretch, String properties) {
        Fabric fabric = new Fabric();
        fabric.setTenantId(tid);
        fabric.setSupplier(supplier);
        fabric.setName(name);
        fabric.setSku(sku);
        fabric.setComposition(composition);
        fabric.setWeightGsm(gsm);
        fabric.setPricePerMeter(price);
        fabric.setColorHex(color);
        fabric.setSustainabilityScore(sustainability);
        fabric.setCareInstructions(care);
        fabric.setStretchPercent(stretch);
        fabric.setPropertiesJson(properties);
        return fabricRepository.save(fabric);
    }

    private void batch(Long tid, Fabric fabric, String code, BigDecimal meters, String origin, String trace, MaterialBatch.Status status) {
        MaterialBatch batch = new MaterialBatch();
        batch.setTenantId(tid);
        batch.setFabric(fabric);
        batch.setBatchCode(code);
        batch.setQuantityMeters(meters);
        batch.setOriginCountry(origin);
        batch.setTraceabilityCode(trace);
        batch.setReceivedAt(LocalDate.now().minusDays(20));
        batch.setStatus(status);
        batchRepository.save(batch);
    }

    private Garment garment(Long tid, Collection collection, Designer designer, String name, String sku, String category,
                            String silhouette, String description, Garment.Status status, boolean ai, String colorway,
                            String palette, BigDecimal price) {
        Garment garment = new Garment();
        garment.setTenantId(tid);
        garment.setCollection(collection);
        garment.setDesigner(designer);
        garment.setName(name);
        garment.setSku(sku);
        garment.setCategory(category);
        garment.setSilhouette(silhouette);
        garment.setDescription(description);
        garment.setStatus(status);
        garment.setAiGenerated(ai);
        garment.setColorway(colorway);
        garment.setPaletteJson(palette);
        garment.setSellPrice(price);
        return garmentRepository.save(garment);
    }

    private void component(Long tid, Garment garment, String name, String type, Fabric fabric, int qty, String notes) {
        GarmentComponent component = new GarmentComponent();
        component.setTenantId(tid);
        component.setGarment(garment);
        component.setName(name);
        component.setComponentType(type);
        component.setFabric(fabric);
        component.setQuantity(qty);
        component.setNotes(notes);
        componentRepository.save(component);
    }

    private void revision(Long tid, Garment garment, int number, String summary, String changes, boolean ai) {
        DesignRevision revision = new DesignRevision();
        revision.setTenantId(tid);
        revision.setGarment(garment);
        revision.setRevisionNumber(number);
        revision.setSummary(summary);
        revision.setChangesJson(changes);
        revision.setAiGenerated(ai);
        revision.setCreatedBy("designer@coutureos.ai");
        revisionRepository.save(revision);
    }

    private void sample(Long tid, Collection collection, Garment garment, String code, Sample.Status status,
                        LocalDate due, String notes) {
        Sample sample = new Sample();
        sample.setTenantId(tid);
        sample.setCollection(collection);
        sample.setGarment(garment);
        sample.setSampleCode(code);
        sample.setStatus(status);
        sample.setDueDate(due);
        sample.setNotes(notes);
        sampleRepository.save(sample);
    }

    private ProductionOrder order(Long tid, Garment garment, String number, int qty, ProductionOrder.Status status,
                                  String line, BigDecimal unitCost, String factory) {
        ProductionOrder order = new ProductionOrder();
        order.setTenantId(tid);
        order.setGarment(garment);
        order.setOrderNumber(number);
        order.setQuantity(qty);
        order.setStatus(status);
        order.setLineName(line);
        order.setUnitCost(unitCost);
        order.setFactoryName(factory);
        order.setDueDate(LocalDate.now().plusDays(30));
        return productionOrderRepository.save(order);
    }

    private ProductionStage stage(Long tid, ProductionOrder order, String name, int sequence,
                                  ProductionStage.Status status, BigDecimal plannedHours) {
        ProductionStage stage = new ProductionStage();
        stage.setTenantId(tid);
        stage.setOrder(order);
        stage.setName(name);
        stage.setSequence(sequence);
        stage.setStatus(status);
        stage.setPlannedHours(plannedHours);
        if (status == ProductionStage.Status.COMPLETE) {
            stage.setStartedAt(LocalDateTime.now().minusDays(10));
            stage.setCompletedAt(LocalDateTime.now().minusDays(5));
        }
        if (status == ProductionStage.Status.IN_PROGRESS) {
            stage.setStartedAt(LocalDateTime.now().minusDays(2));
        }
        return stageRepository.save(stage);
    }

    private void inspection(Long tid, ProductionOrder order, ProductionStage stage, String type,
                            QualityInspection.Result result, int defects, String inspector, String notes) {
        QualityInspection inspection = new QualityInspection();
        inspection.setTenantId(tid);
        inspection.setOrder(order);
        inspection.setStage(stage);
        inspection.setInspectionType(type);
        inspection.setResult(result);
        inspection.setDefectsFound(defects);
        inspection.setInspector(inspector);
        inspection.setNotes(notes);
        inspection.setInspectedAt(LocalDateTime.now().minusDays(4));
        inspectionRepository.save(inspection);
    }

    private void trend(Long tid, String season, String category, String title, FashionTrend.Direction direction,
                       double confidence, String source, String summary, String colors, LocalDate observed) {
        FashionTrend trend = new FashionTrend();
        trend.setTenantId(tid);
        trend.setSeason(season);
        trend.setCategory(category);
        trend.setTitle(title);
        trend.setDirection(direction);
        trend.setConfidence(confidence);
        trend.setSource(source);
        trend.setSummary(summary);
        trend.setColorHexes(colors);
        trend.setObservedAt(observed);
        trendRepository.save(trend);
    }

    private void inventory(Long tid, InventoryItem.Kind kind, Fabric fabric, Garment garment, String location,
                           BigDecimal quantity, String unit, BigDecimal reorderPoint) {
        InventoryItem item = new InventoryItem();
        item.setTenantId(tid);
        item.setKind(kind);
        item.setFabric(fabric);
        item.setGarment(garment);
        item.setLocation(location);
        item.setQuantity(quantity);
        item.setUnit(unit);
        item.setReorderPoint(reorderPoint);
        inventoryRepository.save(item);
    }

    private void sustainability(Long tid, Garment garment, SustainabilityRecord.RecordType type, BigDecimal recovered,
                                BigDecimal co2, SustainabilityRecord.Status status, String notes, String partner) {
        SustainabilityRecord record = new SustainabilityRecord();
        record.setTenantId(tid);
        record.setGarment(garment);
        record.setRecordType(type);
        record.setMaterialRecoveredKg(recovered);
        record.setCo2SavedKg(co2);
        record.setStatus(status);
        record.setNotes(notes);
        record.setPartnerName(partner);
        record.setRecordedAt(LocalDate.now().minusDays(15));
        sustainabilityRepository.save(record);
    }
}
