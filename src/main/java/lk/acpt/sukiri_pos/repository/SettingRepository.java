package lk.acpt.sukiri_pos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import lk.acpt.sukiri_pos.entity.Setting;

public interface SettingRepository extends JpaRepository<Setting, String> {
}
