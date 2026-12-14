export type Role =
  | "BRAND_MANAGER"
  | "DESIGNER"
  | "MANUFACTURER"
  | "SUSTAINABILITY_OFFICER"
  | "ANALYST"
  | "VIEWER";

export interface User {
  id: number;
  email: string;
  fullName: string;
  role: Role;
}

export interface Tenant {
  id: number;
  name: string;
  slug: string;
  plan: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  user: User;
  tenant: Tenant;
}

export interface Session {
  user: User;
  tenant: Tenant;
}

export interface Brand {
  id: number;
  name: string;
  tagline?: string;
  story?: string;
  logoUrl?: string;
  foundedYear?: number;
  createdAt: string;
}

export interface Designer {
  id: number;
  brand: Brand;
  fullName: string;
  email?: string;
  bio?: string;
  specialty?: string;
}

export type LifecycleStatus =
  | "CONCEPT"
  | "DEVELOPMENT"
  | "SAMPLING"
  | "APPROVED"
  | "IN_PRODUCTION"
  | "RELEASED"
  | "ARCHIVED";

export interface Collection {
  id: number;
  brand: Brand;
  name: string;
  season: string;
  year: number;
  description?: string;
  heroTagline?: string;
  lifecycleStatus: LifecycleStatus;
  paletteJson?: string;
  coverImageUrl?: string;
  createdAt: string;
}

export type GarmentStatus =
  | "AI_CONCEPT"
  | "DRAFT"
  | "IN_REVIEW"
  | "SAMPLE"
  | "APPROVED"
  | "IN_PRODUCTION"
  | "ARCHIVED";

export interface Garment {
  id: number;
  collection: Collection;
  designer?: Designer;
  name: string;
  sku: string;
  category?: string;
  silhouette?: string;
  description?: string;
  status: GarmentStatus;
  aiGenerated: boolean;
  glbUrl?: string;
  colorway?: string;
  paletteJson?: string;
  sellPrice?: number;
  createdAt: string;
  updatedAt: string;
}

export interface GarmentComponent {
  id: number;
  garment: Garment;
  name: string;
  componentType?: string;
  fabric?: Fabric;
  quantity?: number;
  notes?: string;
}

export interface Revision {
  id: number;
  garment: Garment;
  revisionNumber: number;
  summary: string;
  changesJson?: string;
  aiGenerated: boolean;
  createdBy?: string;
  createdAt: string;
}

export type AssetType = "IMAGE" | "GLB" | "TEXTURE" | "REFERENCE" | "TECH_PACK" | "DOCUMENT";

export interface DesignAsset {
  id: number;
  garment?: Garment;
  collection?: Collection;
  name: string;
  assetType: AssetType;
  url?: string;
  aiGenerated: boolean;
  contentType?: string;
  sizeBytes?: number;
  uploadedBy?: string;
  createdAt: string;
}

export interface Supplier {
  id: number;
  name: string;
  country?: string;
  contactEmail?: string;
  phone?: string;
  certifications?: string;
  rating?: number;
  sustainabilityScore?: number;
}

export interface Fabric {
  id: number;
  supplier?: Supplier;
  name: string;
  sku: string;
  composition?: string;
  weightGsm?: number;
  pricePerMeter?: number;
  colorHex?: string;
  propertiesJson?: string;
  sustainabilityScore?: number;
  careInstructions?: string;
  stretchPercent?: number;
}

export type BatchStatus = "RECEIVED" | "IN_TESTING" | "RELEASED" | "QUARANTINED" | "CONSUMED";

export interface MaterialBatch {
  id: number;
  fabric: Fabric;
  batchCode: string;
  quantityMeters: number;
  originCountry?: string;
  receivedAt?: string;
  traceabilityCode?: string;
  status: BatchStatus;
  notes?: string;
}

export interface InventoryItem {
  id: number;
  kind: "FABRIC" | "GARMENT";
  fabric?: Fabric;
  garment?: Garment;
  location: string;
  quantity: number;
  unit?: string;
  reorderPoint?: number;
}

export type OrderStatus =
  | "PLANNED"
  | "RELEASED"
  | "IN_PROGRESS"
  | "QUALITY_HOLD"
  | "COMPLETED"
  | "CANCELLED";

export interface ProductionOrder {
  id: number;
  garment: Garment;
  orderNumber: string;
  quantity: number;
  status: OrderStatus;
  lineName?: string;
  dueDate?: string;
  unitCost?: number;
  factoryName?: string;
  createdAt: string;
}

export type StageStatus = "PENDING" | "IN_PROGRESS" | "COMPLETE" | "BLOCKED";

export interface ProductionStage {
  id: number;
  order: ProductionOrder;
  name: string;
  sequence: number;
  status: StageStatus;
  plannedHours?: number;
  actualHours?: number;
  startedAt?: string;
  completedAt?: string;
}

export interface Inspection {
  id: number;
  order: ProductionOrder;
  stage?: ProductionStage;
  inspectionType: string;
  result: "PASS" | "FAIL" | "CONDITIONAL";
  defectsFound: number;
  inspector?: string;
  notes?: string;
  inspectedAt: string;
}

export interface ProductionDetail {
  order: ProductionOrder;
  stages: ProductionStage[];
  inspections: Inspection[];
}

export interface ProductionAnalytics {
  totalOrders: number;
  totalUnits: number;
  ordersByStatus: Record<string, number>;
  plannedCost: number;
  inspections: number;
  passed: number;
  failed: number;
  defects: number;
  defectRatePercent: number;
  lineCapacity: Record<string, { orders: number; units: number }>;
  stagesByStatus: { status: string; count: number }[];
}

export type TrendDirection = "RISING" | "STABLE" | "DECLINING";

export interface Trend {
  id: number;
  season: string;
  category: string;
  title: string;
  direction: TrendDirection;
  confidence: number;
  source?: string;
  summary?: string;
  colorHexes?: string;
  observedAt?: string;
}

export type SustainabilityType = "REUSE" | "REPAIR" | "RECYCLE" | "MATERIAL_RECOVERY" | "DISPOSAL";

export interface SustainabilityRecord {
  id: number;
  garment?: Garment;
  recordType: SustainabilityType;
  materialRecoveredKg?: number;
  co2SavedKg?: number;
  status: "LOGGED" | "VERIFIED" | "CLOSED";
  notes?: string;
  partnerName?: string;
  recordedAt?: string;
}

export interface SustainabilityAnalytics {
  records: number;
  verified: number;
  materialRecoveredKg: number;
  co2SavedKg: number;
  materialDisposedKg: number;
  circularityPercent: number;
  byType: Record<string, { count: number; recoveredKg: number }>;
}

export interface Showroom {
  id: number;
  collection: Collection;
  name: string;
  slug: string;
  themeJson?: string;
  published: boolean;
  heroImageUrl?: string;
  soundtrackUrl?: string;
  description?: string;
  createdAt: string;
}

export interface PublicShowroom {
  showroom: Showroom;
  brand: Brand;
  garments: Garment[];
}

export interface AuditLog {
  id: number;
  actorEmail?: string;
  action: string;
  entityType?: string;
  entityId?: number;
  details?: string;
  createdAt: string;
}

export interface AuditPage {
  content: AuditLog[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface Dashboard {
  summary: {
    brands: number;
    collections: number;
    garments: number;
    aiConcepts: number;
    approvedGarments: number;
    fabricLibrary: number;
    suppliers: number;
    productionOrders: number;
    samplesPending: number;
    qualityFailures: number;
    trendSignals: number;
    showrooms: number;
    inventoryRecords: number;
  };
  garmentsByStatus: Record<string, number>;
  productionByStatus: Record<string, number>;
  sustainability: { records: number; materialRecoveredKg: number; co2SavedKg: number };
  collections: {
    id: number;
    name: string;
    season: string;
    year: number;
    lifecycleStatus: LifecycleStatus;
    garments: number;
  }[];
  recentTrends: Trend[];
}

export interface AiModelInfo {
  models: {
    name: string;
    version: string;
    framework: string;
    task: string;
    classes: string[];
    metrics: { accuracy: number; macroF1: number; testSamples: number };
  }[];
  dataset: {
    name: string;
    version: string;
    samples: number;
    notes: string;
    isDevelopmentData: boolean;
  };
  environment: Record<string, string>;
  trainedAt: string;
}

export interface ClassifyResult {
  category: string;
  silhouette: string;
  confidence: number;
  silhouetteConfidence: number;
  styleTags: string[];
  dominantColors: string[];
  distribution: { label: string; probability: number }[];
  explanation: string;
  modelVersion: string;
  isDevelopmentData: boolean;
  dataset: AiModelInfo["dataset"];
}

export interface SimilarityResult {
  matches: { assetLabel: string; category: string; palette: string[]; score: number }[];
  queryColors: string[];
  indexSize: number;
  note: string;
  modelVersion: string;
}

export interface TrendAnalysisResult {
  season: string;
  region?: string;
  trends: {
    category: string;
    title: string;
    direction: TrendDirection;
    confidence: number;
    summary: string;
    colorHexes: string[];
    source: string;
  }[];
  persistedTrends?: Trend[];
  modelVersion: string;
  note: string;
  dataset: AiModelInfo["dataset"];
}

export interface DemandResult {
  method: string;
  points: { period: string; forecast: number; lower: number; upper: number }[];
  confidence: number;
  observations: number;
  modelVersion: string;
}

export interface MaterialRecommendation {
  category: string;
  season: string;
  materials: { name: string; composition: string; palette: string[]; score: number; reasons: string[] }[];
  modelVersion: string;
}

export interface PaletteResult {
  season: string;
  palettes: { name: string; mood: string; colors: string[]; rationale: string }[];
  modelVersion: string;
}

export interface DesignRecommendation {
  season: string;
  category: string;
  recommendations: {
    title: string;
    silhouette: string;
    colors: string[];
    materials: string[];
    trendAnchor: string;
    rationale: string;
    confidence: number;
    conceptOnly: boolean;
  }[];
  modelVersion: string;
}
