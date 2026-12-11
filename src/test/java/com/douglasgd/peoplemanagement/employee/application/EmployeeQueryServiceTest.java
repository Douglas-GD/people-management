package com.douglasgd.peoplemanagement.employee.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeQueryPort;
import com.douglasgd.peoplemanagement.employee.application.query.EmployeeSortField;
import com.douglasgd.peoplemanagement.employee.application.query.ListEmployeesQuery;
import com.douglasgd.peoplemanagement.employee.application.query.PageRequest;
import com.douglasgd.peoplemanagement.employee.application.query.SearchEmployeesQuery;
import com.douglasgd.peoplemanagement.employee.application.query.SortDirection;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeePage;
import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.PositionId;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EmployeeQueryServiceTest {

    @Test
    void shouldUseSpecifiedPageRequestForListing() {
        RecordingQueryPort port = new RecordingQueryPort();
        PageRequest pageRequest = new PageRequest(1, 50, EmployeeSortField.NAME, SortDirection.ASC);

        new ListEmployeesService(port).execute(new ListEmployeesQuery(pageRequest));

        assertSame(pageRequest, port.listPageRequest);
        assertEquals(EmployeeSortField.ID, port.listPageRequest.secondarySortField());
        assertEquals(SortDirection.ASC, port.listPageRequest.secondarySortDirection());
    }

    @Test
    void shouldUseDefaultPageRequestWhenListingQueryOmitsIt() {
        RecordingQueryPort port = new RecordingQueryPort();

        new ListEmployeesService(port).execute(new ListEmployeesQuery(null));

        assertEquals(PageRequest.DEFAULT_PAGE, port.listPageRequest.page());
        assertEquals(PageRequest.DEFAULT_SIZE, port.listPageRequest.size());
        assertEquals(EmployeeSortField.CREATED_AT, port.listPageRequest.sortField());
        assertEquals(SortDirection.DESC, port.listPageRequest.sortDirection());
        assertEquals(EmployeeSortField.ID, port.listPageRequest.secondarySortField());
        assertEquals(SortDirection.DESC, port.listPageRequest.secondarySortDirection());
    }

    @Test
    void shouldForwardAllSearchFiltersTogether() {
        RecordingQueryPort port = new RecordingQueryPort();
        SearchEmployeesQuery query = new SearchEmployeesQuery(
                "People", new DepartmentId(UUID.randomUUID()), new PositionId(UUID.randomUUID()),
                EmployeeStatus.ACTIVE, "alice@example.com", "Ali", PageRequest.defaults());

        new SearchEmployeesService(port).execute(query);

        assertSame(query, port.searchQuery);
    }

    @Test
    void shouldRejectInvalidPageBounds() {
        assertThrows(IllegalArgumentException.class,
                () -> new PageRequest(-1, 20, EmployeeSortField.ID, SortDirection.ASC));
        assertThrows(IllegalArgumentException.class,
                () -> new PageRequest(0, 0, EmployeeSortField.ID, SortDirection.ASC));
        assertThrows(IllegalArgumentException.class,
                () -> new PageRequest(0, 101, EmployeeSortField.ID, SortDirection.ASC));
        assertThrows(IllegalArgumentException.class,
                () -> new PageRequest(0, 20, null, SortDirection.ASC));
        assertThrows(IllegalArgumentException.class,
                () -> new PageRequest(0, 20, EmployeeSortField.ID, null));
    }

    @Test
    void shouldDefaultAnOmittedSearchPageRequest() {
        SearchEmployeesQuery query = new SearchEmployeesQuery(null, null, null, null, null, null, null);

        assertEquals(PageRequest.defaults(), query.pageRequest());
    }

    @Test
    void shouldRejectNegativeEmployeePageMetadata() {
        assertThrows(IllegalArgumentException.class, () -> new EmployeePage(List.of(), -1, 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new EmployeePage(List.of(), 0, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new EmployeePage(List.of(), 0, 1, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new EmployeePage(List.of(), 0, 1, 0, -1));
    }

    private static final class RecordingQueryPort implements EmployeeQueryPort {
        private PageRequest listPageRequest;
        private SearchEmployeesQuery searchQuery;

        @Override
        public EmployeePage findAll(PageRequest pageRequest) {
            listPageRequest = pageRequest;
            return emptyPage(pageRequest);
        }

        @Override
        public EmployeePage search(SearchEmployeesQuery query) {
            searchQuery = query;
            return emptyPage(query.pageRequest());
        }

        private static EmployeePage emptyPage(PageRequest pageRequest) {
            return new EmployeePage(List.of(), pageRequest.page(), pageRequest.size(), 0, 0);
        }
    }
}
