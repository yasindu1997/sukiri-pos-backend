package lk.acpt.sukiri_pos.service;

import java.util.List;

import lk.acpt.sukiri_pos.dto.request.TableRequest;
import lk.acpt.sukiri_pos.dto.response.TableResponse;

public interface TableService {

    List<TableResponse> findAll(boolean activeOnly);

    TableResponse create(TableRequest request);

    TableResponse update(Long id, TableRequest request);
}
