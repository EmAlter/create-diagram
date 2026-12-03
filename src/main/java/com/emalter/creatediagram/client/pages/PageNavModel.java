package com.emalter.creatediagram.client.pages;

import com.emalter.creatediagram.component.DiagramBookData;
import com.emalter.creatediagram.component.DiagramData;
import com.emalter.creatediagram.logic.DiagramNetworking;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class PageNavModel {
    private final List<DiagramData> pages = new ArrayList<>();
    private final Set<Integer> unreadPages = new HashSet<>();
    private int currentPage = 0;
    private int serverRevision = 0;

    private boolean wifiEnabled = false;
    private boolean dropdownOpen = false;
    private boolean loadingTargets = false;
    private final List<DiagramNetworking.WifiTarget> targets = new ArrayList<>();

    public PageNavModel() {
        loadBook(DiagramBookData.singleEmpty());
    }

    public void loadBook(DiagramBookData initialData) {
        this.pages.clear();
        this.unreadPages.clear();
        if (initialData == null || initialData.pages().isEmpty()) {
            this.pages.add(DiagramData.empty());
            this.currentPage = 0;
            this.serverRevision = 0;
        } else {
            this.pages.addAll(initialData.pages());
            this.currentPage = initialData.safeCurrentPage();
            this.serverRevision = initialData.revision();
            for (int idx : initialData.safeUnreadPages()) {
                if (idx >= 0 && idx < this.pages.size() && idx != this.currentPage) {
                    this.unreadPages.add(idx);
                }
            }
        }
    }

    public int getCurrentPage() { return currentPage; }
    public int getPageCount() { return pages.size(); }
    public boolean canGoPrev() { return currentPage > 0; }
    public boolean canGoNext() { return currentPage < pages.size() - 1; }
    public boolean canDeletePage() { return pages.size() > 1; }
    public boolean canAddPage() {
        return pages.size() < DiagramBookData.MAX_PAGES;
    }
    public DiagramData getCurrentPageData() { return pages.get(currentPage); }
    public boolean hasUnreadPages() { return !unreadPages.isEmpty(); }

    public boolean isWifiEnabled() { return wifiEnabled; }
    public void setWifiEnabled(boolean wifiEnabled) { this.wifiEnabled = wifiEnabled; }

    public boolean isDropdownOpen() { return dropdownOpen; }
    public void setDropdownOpen(boolean dropdownOpen) { this.dropdownOpen = dropdownOpen; }

    public boolean isLoadingTargets() { return loadingTargets; }
    public void setLoadingTargets(boolean loadingTargets) { this.loadingTargets = loadingTargets; }

    public List<DiagramNetworking.WifiTarget> getTargets() { return targets; }
    public void setTargets(List<DiagramNetworking.WifiTarget> newTargets) {
        this.targets.clear();
        this.targets.addAll(newTargets);
        this.loadingTargets = false;
    }

    public void appendReceivedPage(DiagramData receivedPage, int newRevision) {
        this.serverRevision = Math.max(this.serverRevision, newRevision);
        if (this.pages.size() >= DiagramBookData.MAX_PAGES) {
            return;
        }
        int insertIndex = this.pages.size();
        this.unreadPages.add(insertIndex);
        this.pages.add(receivedPage);
    }

    private DiagramData preservePageAuthor(DiagramData snapshot) {
        Optional<String> existingAuthor = pages.get(currentPage).updatedBy();
        return existingAuthor.map(snapshot::withUpdatedBy).orElse(snapshot);
    }

    public DiagramData selectPage(int targetIndex, DiagramData currentCanvasSnapshot) {
        if (targetIndex < 0 || targetIndex >= pages.size() || targetIndex == currentPage) {
            return null;
        }
        pages.set(currentPage, preservePageAuthor(currentCanvasSnapshot));
        currentPage = targetIndex;
        unreadPages.remove(currentPage);
        return pages.get(currentPage);
    }

    public DiagramData createAndSelectNewPage(DiagramData currentCanvasSnapshot) {
        if (!canAddPage()) {
            return null;
        }
        pages.set(currentPage, preservePageAuthor(currentCanvasSnapshot));
        int insertIndex = currentPage + 1;

        Set<Integer> shifted = new HashSet<>();
        for (int idx : this.unreadPages) {
            shifted.add(idx >= insertIndex ? idx + 1 : idx);
        }
        this.unreadPages.clear();
        this.unreadPages.addAll(shifted);

        DiagramData blank = DiagramData.empty();
        pages.add(insertIndex, blank);
        currentPage = insertIndex;
        return blank;
    }

    public DiagramData deleteCurrentPage() {
        if (!canDeletePage()) {
            return null;
        }
        int removedIndex = currentPage;
        pages.remove(removedIndex);

        Set<Integer> shifted = new HashSet<>();
        for (int idx : this.unreadPages) {
            if (idx < removedIndex) shifted.add(idx);
            else if (idx > removedIndex) shifted.add(idx - 1);
        }
        this.unreadPages.clear();
        this.unreadPages.addAll(shifted);

        if (currentPage >= pages.size()) {
            currentPage = pages.size() - 1;
        }
        unreadPages.remove(currentPage);
        return pages.get(currentPage);
    }

    public DiagramBookData toBookData(DiagramData currentCanvasSnapshot, boolean menuOpen) {
        pages.set(currentPage, preservePageAuthor(currentCanvasSnapshot));
        List<Integer> sortedUnread = this.unreadPages.stream().sorted().toList();
        return new DiagramBookData(List.copyOf(pages), currentPage, menuOpen, this.serverRevision, sortedUnread);
    }
}