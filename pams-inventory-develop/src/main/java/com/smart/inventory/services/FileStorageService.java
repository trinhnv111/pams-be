package com.smart.inventory.services;

import com.smart.client.exceptions.BaseException;
import com.smart.client.exceptions.Errors;
import jakarta.activation.MimetypesFileTypeMap;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.util.IOUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.smart.client.exceptions.ApplicationException;
import com.smart.inventory.dto.FileStorageProperties;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FileStorageService {

	private static final Logger log = LogManager.getLogger(FileStorageService.class);
	private final Path fileStorageLocation;

	@Getter
	private final String tempExportExcel;

	public FileStorageService(FileStorageProperties fileStorageProperties) throws BaseException {
		this.fileStorageLocation = Paths.get(fileStorageProperties.getTempExportExcel()).toAbsolutePath().normalize();
		this.tempExportExcel = fileStorageLocation.toString();
		try {
			Files.createDirectories(this.fileStorageLocation);
		} catch (Exception ex) {
			throw new BaseException(
					new Object[] { "Could not create the directory where the uploaded files will be stored." },
					Errors.INTERNAL_SERVER_ERROR, null);
		}
	}

	public Resource loadFileAsResource(String fileName) throws BaseException {
		try {
			Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
			Resource resource = new UrlResource(filePath.toUri());
			if (resource.exists()) {
				return resource;
			} else {
				throw new ApplicationException("File not found");
			}
		} catch (MalformedURLException ex) {
			throw new BaseException(new Object[] { "File not found" }, Errors.NOT_FOUND, null);
		}
	}

	public HttpHeaders loadHttpHeaders(Resource resource) throws IOException {
		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_TYPE, new MimetypesFileTypeMap().getContentType(resource.getFile()));
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"");
		return headers;
	}

	public void copyToResponseThenDeleteFile(String fileName, HttpServletResponse response) throws IOException {
		Resource resource = loadFileAsResource(fileName);
		response.addHeader(HttpHeaders.CONTENT_TYPE, new MimetypesFileTypeMap().getContentType(resource.getFile()));
		response.addHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"");
		File file = new File(fileName);
		try (FileInputStream fis = new FileInputStream(file); OutputStream os = response.getOutputStream();) {
			IOUtils.copy(fis, os);
		} catch (IOException e) {
			throw new ResponseStatusException(HttpStatus.MULTI_STATUS, "file.path.not.exists");
		} finally {
			if (file.exists()) {
				Files.delete(file.toPath());
			}
		}
	}

	public void deleteFileWhenException(String fileName) {
		if (StringUtils.isEmpty(fileName)) {
			return;
		}
		File file = new File(fileName);
		if (file.exists()) {
			try {
				Files.delete(file.toPath());
			} catch (IOException e) {
				FileStorageService.log.error(e.getMessage(), e);
			}
		}
	}

//	public String saveFile(String relativePath, MultipartFile multipartFile) throws BaseException {
//		Path folderPath = Paths.get(this.fileStorageLocation.normalize().toString(), relativePath).normalize();
//		String fileName = multipartFile.getOriginalFilename();
//		Path filePath = folderPath.resolve(fileName);
//		if (!folderPath.toFile().exists()) {
//			try {
//				FileUtils.forceMkdirParent(filePath.toFile());
//			} catch (IOException e) {
//				FileStorageService.log.error(e.getMessage(), e);
//				throw new BaseException(new Object[] { "Lỗi tạo thư mục" }, Errors.FILE_FORMAT_INVALID, null);
//			}
//		}
//		while (filePath.toFile().exists()) {
//			String prefix = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
//			filePath = folderPath.resolve(prefix + "_" + fileName);
//		}
//		try {
//			multipartFile.transferTo(filePath);
//		} catch (IllegalStateException | IOException e) {
//			FileStorageService.log.error(e.getMessage(), e);
//			throw new BaseException(new Object[] { "Lỗi tạo file" }, Errors.FILE_FORMAT_INVALID, null);
//		}
//		return this.fileStorageLocation.normalize().relativize(filePath).normalize().toString().replace("\\", "/");
//	}

	public String getAbsolutePath(String relativePath) {
		return Paths.get(this.fileStorageLocation.normalize().toString(), relativePath).normalize().toFile()
				.getAbsolutePath();
	}
}
