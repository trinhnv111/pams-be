package com.smart.inventory.utils;

public class GenerateDocxUtil {
//    private static Logger log = LogManager.getLogger(GenerateDocxUtil.class);
//
//    private GenerateDocxUtil() {
//    }
//
//    public static void save(String relativeTemplatePath, String keyClass, Class<?> clazz, Object dataClass,
//                            HttpServletResponse response, String outputFilename, boolean isList) {
//        // 1) Load Docx file by filling Velocity template engine and cache it to the
//        // registry
//        try (InputStream inputStream = new ClassPathResource(relativeTemplatePath).getInputStream()) {
//            response.addHeader(HttpHeaders.CONTENT_TYPE,
//                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document; charset=UTF-8");
//            response.addHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + outputFilename + "\"");
//            GenerateDocxUtil.save(inputStream, keyClass, clazz, dataClass, response.getOutputStream(), isList);
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//    }
//
//    public static void save(byte[] bytes, String keyClass, Class<?> clazz, Object dataClass,
//                            HttpServletResponse response, String outputFilename, boolean isList) {
//        // 1) Load Docx file by filling Velocity template engine and cache it to the
//        // registry
//        try (InputStream inputStream = new ByteArrayInputStream(bytes)) {
//            response.addHeader(HttpHeaders.CONTENT_TYPE,
//                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document; charset=UTF-8");
//            response.addHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + outputFilename + "\"");
//            GenerateDocxUtil.save(inputStream, keyClass, clazz, dataClass, response.getOutputStream(), isList);
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//    }
//
//    public static void save(String relativeTemplatePath, String keyClass, Class<?> clazz, Object dataClass,
//                            String outputFilename, boolean isList) {
//        // 1) Load Docx file by filling Velocity template engine and cache it to the
//        // registry
//        try (InputStream inputStream = new ClassPathResource(relativeTemplatePath).getInputStream()) {
//            GenerateDocxUtil.save(inputStream, keyClass, clazz, dataClass, new FileOutputStream(outputFilename), isList);
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//    }
//
//    private static void save(InputStream is, String keyClass, Class<?> clazz, Object dataClass,
//                             OutputStream outputStream, boolean isList) throws XDocReportException, IOException {
//        IXDocReport report = XDocReportRegistry.getRegistry().loadReport(is, TemplateEngineKind.Velocity);
//
//        // 2) Create fields metadata to manage lazy loop (#forech velocity) for table
//        // row.
//        // Create FieldsMetadata by setting Velocity as template engine
//
//        FieldsMetadata fieldsMetadata = report.createFieldsMetadata();
//        // Load fields metadata from Java Class
//        fieldsMetadata.load(keyClass, clazz, isList);
//        // Load is called with true because model is a list of Developer.
////        fieldsMetadata.load("developers", Developer.class, true)
//
//        // 3) Create context Java model
//        IContext context = report.createContext();
//        context.put(keyClass, dataClass);
////        // Register developers list
////        context.put("developers", getDevelopers())
//
//        // 4) Generate report by merging Java model with the Docx
//        // Add header response
//
//        report.process(context, outputStream);
//    }
}
