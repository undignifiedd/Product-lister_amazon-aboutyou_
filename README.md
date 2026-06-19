# Product Lister

A Java automation tool that parses structured product information and generates 
bulk upload Excel files for e-commerce marketplaces.

## What it does
- Parses a structured text file containing product data (colors, sizes, SKUs, EANs, prices)
- Dynamically maps data to marketplace-specific Excel templates using Apache POI
- Supports both AboutYou and Amazon bulk upload formats
- Persists category configuration across runs via JSON (Gson)
- Handles dropdown value resolution through a two-layer HashMap system

## Tech Stack
Java, Apache POI, Gson

## Use Case
Built to automate product listing creation for a German e-commerce client — 
reduced manual Excel work across hundreds of product variants per season.
