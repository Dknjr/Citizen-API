package com.spirit.Citizen;

import com.spirit.Citizen.services.storage.FileStorage;
import com.spirit.Citizen.services.storage.LocalFileStorageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CitizenApplicationTests {

	@Autowired
	private FileStorage fileStorage;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void startsWithoutGoogleCloudCredentials() {
		// Sans GCP_CREDENTIALS_BASE64, l'application démarre avec le stockage local
		assertThat(fileStorage).isInstanceOf(LocalFileStorageService.class);
	}

	@Test
	void storedFileIsServedUnderUploads() throws Exception {
		byte[] photo = {1, 2, 3, 4};
		String url = fileStorage.store(new MockMultipartFile("fichier", "nid-de-poule.jpg", "image/jpeg", photo));

		String path = url.substring(url.indexOf("/uploads/"));
		mockMvc.perform(get(path))
				.andExpect(status().isOk())
				.andExpect(content().bytes(photo));
	}

}
